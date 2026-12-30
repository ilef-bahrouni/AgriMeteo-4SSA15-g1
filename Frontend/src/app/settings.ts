/** Adresses vues par le navigateur. Toutes les requetes metier passent par la Gateway. */
export const settings = {
  gateway: 'http://localhost:8095',
  keycloak: { url: 'http://localhost:8080', realm: 'agrimeteo', clientId: 'agrimeteo-front' },
};
