import { provideZonelessChangeDetection } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { App } from './app/app';
import { auth } from './app/auth';
import { CrudPage } from './app/crud-page';
import { Dashboard } from './app/dashboard';
import { Profile } from './app/profile';

auth.start()
  .then(() => bootstrapApplication(App, {
    providers: [
      provideZonelessChangeDetection(),
      provideRouter([
        { path: '', component: Dashboard },
        { path: 'profil', component: Profile },
        { path: ':key', component: CrudPage },
      ], withComponentInputBinding()),
    ],
  }))
  .catch(() => {
    document.body.textContent = 'Connexion impossible : verifiez que Keycloak est demarre sur http://localhost:8080.';
  });
