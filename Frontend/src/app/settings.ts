/** Adresses vues par le navigateur. Toutes les requetes metier passent par la Gateway. */
export const settings = {
  gateway: 'http://localhost:8095',
  keycloak: { url: 'http://localhost:8180', realm: 'agrimeteo', clientId: 'agrimeteo-front' },
};
