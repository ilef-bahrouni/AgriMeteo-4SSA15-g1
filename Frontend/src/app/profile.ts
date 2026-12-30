import { Component, signal } from '@angular/core';
import { api, Row } from './api';
import { auth } from './auth';

const CATEGORIES = [['weatherAlerts', 'Alertes météo'], ['irrigationAlerts', "Conseils d'irrigation"],
  ['pestAlerts', 'Alertes ravageurs'], ['sensorAlerts', 'Pannes de capteurs']] as const;

@Component({
  selector: 'app-profile',
  template: `
    <header class="page-head"><div><p class="service">User et Notification</p><h1>Mon profil</h1></div></header>
    <div aria-live="polite">@if (message()) { <p class="message" [class.ok]="ok()" [class.bad]="!ok()">{{ message() }}</p> }</div>
    @if (user(); as u) {
      <form class="panel" (submit)="saveUser($event)">
        <h2>Coordonnées de {{ u['username'] }}</h2>
        <div class="grid">
          <label><span>Nom complet *</span><input name="fullName" required [value]="u['fullName'] ?? ''"></label>
          <label><span>E-mail *</span><input name="email" type="email" required [value]="u['email'] ?? ''"></label>
          <label><span>Téléphone</span><input name="phone" [value]="u['phone'] ?? ''"></label>
          <label><span>Région</span><input name="region" [value]="u['region'] ?? ''"></label>
        </div>
        <button class="primary" type="submit">Enregistrer</button>
      </form>
    }
    @if (preferences(); as p) {
      <form class="panel" (submit)="savePreferences($event)">
        <h2>Notifications à recevoir</h2>
        @for (c of categories; track c[0]) {
          <label class="check"><span>{{ c[1] }}</span><input type="checkbox" [name]="c[0]" [checked]="!!p[c[0]]"></label>
        }
        <button class="primary" type="submit">Enregistrer</button>
      </form>
    }
  `,
})
export class Profile {
  readonly categories = CATEGORIES;
  readonly user = signal<Row | null>(null);
  readonly preferences = signal<Row | null>(null);
  readonly message = signal('');
  readonly ok = signal(true);
  private readonly preferencesPath = '/api/notifications/preferences/' + encodeURIComponent(auth.username());

  constructor() {
    this.attempt(async () => this.user.set(await api<Row>('GET', '/api/users/me')));
    this.attempt(async () => this.preferences.set(await api<Row>('GET', this.preferencesPath)));
  }

  saveUser(event: Event) {
    const data = this.read(event);
    this.attempt(async () => {
      this.user.set(await api<Row>('PUT', `/api/users/${this.user()!.id}`, Object.fromEntries(data.entries())));
    }, 'Profil enregistré.');
  }

  savePreferences(event: Event) {
    const data = this.read(event);
    const body = { ...Object.fromEntries(CATEGORIES.map(([name]) => [name, data.has(name)])), channel: 'IN_APP' };
    this.attempt(async () => this.preferences.set(await api<Row>('PUT', this.preferencesPath, body)), 'Préférences enregistrées.');
  }

  private read(event: Event): FormData {
    event.preventDefault();
    return new FormData(event.target as HTMLFormElement);
  }

  private async attempt(work: () => Promise<void>, done = '') {
    try {
      await work();
      if (done) {
        this.ok.set(true);
        this.message.set(done);
      }
    } catch (e) {
      this.ok.set(false);
      this.message.set((e as Error).message);
    }
  }
}
