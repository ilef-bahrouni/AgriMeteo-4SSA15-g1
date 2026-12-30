import { Component, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { auth } from './auth';
import { resources } from './resources';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <aside [class.open]="menu()">
      <a class="brand" routerLink="/" (click)="menu.set(false)">AgriMeteo</a>
      <nav aria-label="Navigation principale" (click)="menu.set(false)">
        <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Tableau de bord</a>
        @for (g of groups; track g.service) {
          <p>{{ g.service }}</p>
          @for (r of g.items; track r.key) { <a [routerLink]="'/' + r.key" routerLinkActive="active">{{ r.title }}</a> }
        }
      </nav>
    </aside>
    <div class="main">
      <div class="topbar">
        <button type="button" class="menu" (click)="menu.set(!menu())" [attr.aria-expanded]="menu()">Menu</button>
        <a routerLink="/profil">{{ username }} ({{ admin ? 'administrateur' : 'agriculteur' }})</a>
        <button type="button" (click)="logout()">Se déconnecter</button>
      </div>
      <main><router-outlet /></main>
    </div>
  `,
})
export class App {
  readonly menu = signal(false);
  readonly username = auth.username();
  readonly admin = auth.isAdmin();
  readonly logout = auth.logout;
  readonly groups = [...new Set(resources.map((r) => r.service))]
    .map((service) => ({ service, items: resources.filter((r) => r.service === service && (r.key !== 'utilisateurs' || this.admin)) }))
    .filter((g) => g.items.length);
}
