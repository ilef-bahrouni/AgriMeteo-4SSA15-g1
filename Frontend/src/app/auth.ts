import Keycloak from 'keycloak-js';
import { settings } from './settings';

/** Connexion deleguee a Keycloak (Authorization Code + PKCE) : l'application ne voit jamais le mot de passe. */
const keycloak = new Keycloak(settings.keycloak);

export const auth = {
  start: () => keycloak.init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false }),
  username: () => (keycloak.tokenParsed?.['preferred_username'] as string) ?? '',
  isAdmin: () => keycloak.hasResourceRole('admin', 'apiGateway'),
  logout: () => keycloak.logout({ redirectUri: window.location.origin }),
  async token(): Promise<string> {
    try {
      await keycloak.updateToken(30);
    } catch {
      await keycloak.login();
    }
    return keycloak.token ?? '';
  },
};
