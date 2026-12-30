import { Component, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { api, Row } from './api';
import { labels } from './resources';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink],
  template: `
    <header class="page-head"><div><p class="service">AgriMeteo</p><h1>Tableau de bord</h1></div>
      <button type="button" (click)="load()">Actualiser</button></header>
    <div class="cards">
      @for (c of cards(); track c.title) {
        <a class="card" [routerLink]="c.link"><span>{{ c.title }}</span><strong>{{ c.value }}</strong></a>
      }
    </div>
    <section class="panel">
      <h2>Conseils d'irrigation à traiter</h2>
      @for (r of pending(); track r.id) {
        <p class="line"><span class="tag" [attr.data-level]="r['priority']">{{ level(r['priority']) }}</span>
          <strong>{{ r['fieldName'] }}</strong> {{ r['description'] }}</p>
      } @empty { <p class="muted">Aucun conseil en attente.</p> }
    </section>
    <section class="panel">
      <h2>Notifications non lues</h2>
      @for (n of unread(); track n.id) { <p class="line"><strong>{{ n['title'] }}</strong> {{ n['message'] }}</p> }
      @empty { <p class="muted">Tout est lu.</p> }
    </section>
  `,
})
export class Dashboard {
  readonly cards = signal<{ title: string; value: string; link: string }[]>([]);
  readonly pending = signal<Row[]>([]);
  readonly unread = signal<Row[]>([]);
  readonly level = (value: unknown) => labels[String(value)] ?? '';

  constructor() {
    this.load();
  }

  async load() {
    // Un service arrete n'empeche pas les autres de s'afficher.
    const get = (path: string) => api<Row[]>('GET', path).catch(() => null);
    const [parcels, sensors, risks, recommendations, notifications] = await Promise.all([
      get('/api/parcels'), get('/api/sensors'), get('/api/pests/risks'),
      get('/api/irrigation/recommendations'), get('/api/notifications')]);
    const latest = new Map<unknown, Row>();
    for (const r of risks ?? []) if (!latest.has(r['fieldId'])) latest.set(r['fieldId'], r);
    const count = (rows: unknown[] | null) => (rows ? String(rows.length) : 'indisponible');
    this.pending.set((recommendations ?? []).filter((r) => r['status'] === 'PENDING').slice(0, 5));
    this.unread.set((notifications ?? []).filter((n) => n['status'] === 'UNREAD').slice(0, 5));
    this.cards.set([
      { title: 'Parcelles', value: count(parcels), link: '/parcelles' },
      { title: 'Capteurs', value: count(sensors), link: '/capteurs' },
      { title: 'Parcelles à risque élevé', value: risks ? String([...latest.values()].filter((r) => r['riskLevel'] === 'HIGH').length) : 'indisponible', link: '/risques' },
      { title: 'Notifications non lues', value: notifications ? String(notifications.filter((n) => n['status'] === 'UNREAD').length) : 'indisponible', link: '/notifications' }]);
  }
}
