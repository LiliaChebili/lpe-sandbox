import Keycloak from 'keycloak-js';
const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL || 'http://localhost:8080',
  realm: 'lpe', clientId: 'lpe-web',
});
export const auth = {
  async init() {
    await keycloak.init({ onLoad: 'check-sso', pkceMethod: 'S256', checkLoginIframe: false });
    return this.user();
  },
  user() {
    if (!keycloak.authenticated) return null;
    return { name: keycloak.tokenParsed?.preferred_username || 'Membre', roles: keycloak.tokenParsed?.lpe_roles || [] };
  },
  login: () => keycloak.login({ redirectUri: window.location.origin + '/' }),
  logout: () => keycloak.logout({ redirectUri: window.location.origin + '/' }),
  async token() {
    if (!keycloak.authenticated) throw new Error('Connectez-vous pour continuer.');
    try { await keycloak.updateToken(30); }
    catch { keycloak.clearToken(); throw new Error('Votre session a expiré. Reconnectez-vous.'); }
    return keycloak.token;
  },
};
