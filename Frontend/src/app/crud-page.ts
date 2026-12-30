import { Component, computed, effect, input, signal, untracked } from '@angular/core';
import { api, ApiError, Row } from './api';
import { auth } from './auth';
import { Action, Field, labels, resources } from './resources';

/** Page generique : liste, details, creation, modification et suppression d'une ressource de l'API. */
@Component({
  selector: 'app-crud-page',
  template: `
    @let r = resource();
    <header class="page-head">
      <div><p class="service">{{ r.service }}</p><h1>{{ r.title }}</h1></div>
      <div class="row">
        <button type="button" (click)="load()">Actualiser</button>
        @if (canCreate()) { <button type="button" class="primary" (click)="open(null)">Ajouter</button> }
      </div>
    </header>

    <div aria-live="polite">
      @if (success()) { <p class="message ok">{{ success() }}</p> }
      @if (error()) { <p class="message bad">{{ error() }}</p> }
    </div>

    @if (editing()) {
      <form class="panel" (submit)="save($event)">
        <h2>{{ current() ? 'Modifier' : 'Ajouter' }} : {{ r.one }}</h2>
        <div class="grid">
          @for (f of r.fields; track f.name) {
            <label [class.wide]="f.type === 'textarea'" [class.check]="f.type === 'checkbox'">
              <span>{{ f.label }}{{ f.required ? ' *' : '' }}</span>
              @switch (f.type) {
                @case ('textarea') {
                  <textarea [name]="f.name" [value]="text(f)" [required]="!!f.required" maxlength="500" (input)="set(f, $event)"></textarea>
                }
                @case ('select') {
                  <select [name]="f.name" [required]="!!f.required" (change)="set(f, $event)">
                    <option value="" [selected]="!text(f)">Choisir...</option>
                    @for (o of optionsOf(f); track o.value) {
                      <option [value]="o.value" [selected]="o.value === text(f)">{{ o.label }}</option>
                    }
                  </select>
                }
                @case ('checkbox') { <input type="checkbox" [name]="f.name" [checked]="!!model()[f.name]" (change)="set(f, $event)"> }
                @default {
                  <input [type]="f.type ?? 'text'" [name]="f.name" [value]="text(f)" [required]="!!f.required"
                         [attr.min]="f.min ?? null" [attr.max]="f.max ?? null" [attr.step]="f.type === 'number' ? 'any' : null"
                         (input)="set(f, $event)">
                }
              }
              @if (fieldErrors()[f.name]) { <small class="bad-text">{{ fieldErrors()[f.name] }}</small> }
            </label>
          }
        </div>
        <div class="row">
          <button type="submit" class="primary" [disabled]="busy()">{{ busy() ? 'Enregistrement...' : 'Enregistrer' }}</button>
          <button type="button" (click)="editing.set(false)">Annuler</button>
        </div>
      </form>
    }

    @if (details(); as d) {
      <section class="panel">
        <h2>Détails</h2>
        <dl>@for (e of entries(d); track e[0]) { <dt>{{ e[0] }}</dt><dd>{{ e[1] }}</dd> }</dl>
        <button type="button" (click)="details.set(null)">Fermer</button>
      </section>
    }

    @if (loading()) { <p class="muted">Chargement...</p> }
    @else if (!rows().length && !error()) { <p class="panel muted">{{ r.empty }}</p> }
    @else if (rows().length) {
      <div class="table"><table>
        <thead><tr>@for (c of r.columns; track c.name) { <th scope="col">{{ c.label }}</th> }<th scope="col">Actions</th></tr></thead>
        <tbody>
          @for (row of rows(); track row.id) {
            <tr>
              @for (c of r.columns; track c.name) {
                <td>@if (isLevel(row[c.name])) { <span class="tag" [attr.data-level]="row[c.name]">{{ show(row[c.name], c.name) }}</span> }
                    @else { {{ show(row[c.name], c.name) }} }</td>
              }
              <td class="actions">
                <button type="button" (click)="view(row)">Voir</button>
                @for (a of r.actions ?? []; track a.label) {
                  @if (!a.when || a.when(row)) { <button type="button" [disabled]="busy()" (click)="run(a, row)">{{ a.label }}</button> }
                }
                @if (canEdit()) { <button type="button" (click)="open(row)">Modifier</button> }
                @if (canDelete()) { <button type="button" class="danger" (click)="remove(row)">Supprimer</button> }
              </td>
            </tr>
          }
        </tbody>
      </table></div>
    }
  `,
})
export class CrudPage {
  readonly key = input.required<string>();
  readonly resource = computed(() => resources.find((r) => r.key === this.key()) ?? resources[0]);
  private readonly mayWrite = computed(() => !this.resource().adminWrites || auth.isAdmin());
  readonly canCreate = computed(() => this.resource().canCreate !== false && this.mayWrite());
  readonly canEdit = computed(() => this.resource().canEdit !== false && this.mayWrite());
  readonly canDelete = computed(() => this.resource().canDelete ?? this.mayWrite());

  readonly rows = signal<Row[]>([]);
  readonly loading = signal(false);
  readonly busy = signal(false);
  readonly error = signal('');
  readonly success = signal('');
  readonly editing = signal(false);
  readonly current = signal<Row | null>(null);
  readonly details = signal<Row | null>(null);
  readonly model = signal<Row>({});
  readonly fieldErrors = signal<Record<string, string>>({});
  private readonly lookups = signal<Record<string, { value: string; label: string }[]>>({});

  constructor() {
    effect(() => {
      this.resource();
      untracked(() => {
        this.rows.set([]);
        this.editing.set(false);
        this.details.set(null);
        this.success.set('');
        this.load();
      });
    });
  }

  async load() {
    const r = this.resource();
    this.loading.set(true);
    this.error.set('');
    try {
      const [rows] = await Promise.all([api<Row[]>('GET', r.path), this.loadLookups(r.fields)]);
      if (r === this.resource()) this.rows.set([...rows].reverse().sort((a, b) => this.date(b).localeCompare(this.date(a))));
    } catch (e) {
      if (r === this.resource()) this.fail(e);
    } finally {
      this.loading.set(false);
    }
  }

  private async loadLookups(fields: Field[]) {
    for (const f of fields.filter((x) => x.from)) {
      const rows = await api<Row[]>('GET', f.from!.path);
      this.lookups.update((l) => ({ ...l, [f.name]: rows.map((x) => ({ value: String(x.id), label: f.from!.label(x) })) }));
    }
  }

  open(row: Row | null) {
    const model: Row = {};
    for (const f of this.resource().fields) model[f.name] = row ? row[f.name] : f.initial;
    this.model.set(model);
    this.current.set(row);
    this.fieldErrors.set({});
    this.details.set(null);
    this.success.set('');
    this.error.set('');
    this.editing.set(true);
    window.scrollTo({ top: 0 });
  }

  set(field: Field, event: Event) {
    const el = event.target as HTMLInputElement;
    const value = field.type === 'checkbox' ? el.checked
      : el.value === '' ? null
      : field.type === 'number' || field.from?.numeric ? Number(el.value) : el.value;
    this.model.update((m) => ({ ...m, [field.name]: value }));
  }

  async save(event: Event) {
    event.preventDefault();
    const r = this.resource();
    const row = this.current();
    await this.guard(async () => {
      await api(row ? 'PUT' : 'POST', row ? `${r.path}/${row.id}` : r.path, this.model());
      this.editing.set(false);
      this.success.set(row ? 'Modification enregistrée.' : 'Élément ajouté.');
      await this.load();
    });
  }

  async view(row: Row) {
    if (this.resource().key === 'risques') return this.details.set(row);
    await this.guard(async () => this.details.set(await api<Row>('GET', `${this.resource().path}/${row.id}`)));
    window.scrollTo({ top: 0 });
  }

  async remove(row: Row) {
    if (!confirm(`Supprimer définitivement : ${this.resource().one} ?`)) return;
    await this.guard(async () => {
      await api('DELETE', `${this.resource().path}/${row.id}`);
      this.success.set('Élément supprimé.');
      await this.load();
    });
  }

  async run(action: Action, row: Row) {
    await this.guard(async () => {
      await api(action.method, action.path(row));
      this.success.set(action.done);
      await this.load();
    });
  }

  private async guard(work: () => Promise<void>) {
    this.busy.set(true);
    this.error.set('');
    this.success.set('');
    this.fieldErrors.set({});
    try {
      await work();
    } catch (e) {
      this.fail(e);
    } finally {
      this.busy.set(false);
    }
  }

  private fail(e: unknown) {
    this.error.set(e instanceof Error ? e.message : 'Une erreur est survenue.');
    if (e instanceof ApiError) this.fieldErrors.set(e.fields);
  }

  private date(row: Row): string {
    const key = ['recommendationDate', 'assessedAt', 'createdAt', 'dateHeure', 'startDate'].find((k) => row[k]);
    return key ? String(row[key]) : '';
  }

  optionsOf = (f: Field) => (f.from ? this.lookups()[f.name] ?? [] : f.options ?? []);
  isLevel = (value: unknown) => ['LOW', 'MEDIUM', 'HIGH'].includes(String(value));

  text(f: Field): string {
    const value = this.model()[f.name];
    if (value === null || value === undefined) return '';
    return f.type === 'datetime-local' ? String(value).slice(0, 16) : String(value);
  }

  show(value: unknown, column: string): string {
    if (value === null || value === undefined || value === '') return '-';
    const found = this.lookups()[column]?.find((o) => o.value === String(value));
    if (found) return found.label;
    const text = String(value);
    if (/^\d{4}-\d{2}-\d{2}T/.test(text)) {
      return new Date(text).toLocaleString('fr-FR', { dateStyle: 'short', timeStyle: 'short' });
    }
    return labels[text] ?? text;
  }

  entries(row: Row): [string, string][] {
    const r = this.resource();
    return Object.entries(row).filter(([, v]) => typeof v !== 'object' || v === null).map(([k, v]) => [
      r.fields.find((f) => f.name === k)?.label ?? r.columns.find((c) => c.name === k)?.label ?? k, this.show(v, k)]);
  }
}
