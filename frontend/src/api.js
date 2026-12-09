export function createApi(auth) {
  async function request(path, options = {}) {
    const token = await auth.token();
    let response;
    try {
      response = await fetch(path, {
        ...options, signal: AbortSignal.timeout(15000),
        headers: { Authorization: `Bearer ${token}`, ...(options.body ? { 'Content-Type': 'application/json' } : {}) },
      });
    } catch { throw new Error('Le service est indisponible. Réessayez dans quelques instants.'); }
    if (!response.ok) {
      if (response.status === 401) throw new Error('Votre session a expiré. Reconnectez-vous.');
      if (response.status === 403) throw new Error('Votre compte ne dispose pas des droits nécessaires.');
      const error = await response.json().catch(() => ({}));
      throw new Error(error.detail || 'La demande a échoué. Réessayez.');
    }
    return response.status === 204 ? null : response.json();
  }
  return {
    list: (type, page) => request(`/api/annonces?page=${page}&taille=12${type ? '&type=' + encodeURIComponent(type) : ''}`),
    publish: (data) => request('/api/annonces', { method: 'POST', body: JSON.stringify(data) }),
    remove: (id) => request('/api/annonces/' + encodeURIComponent(id), { method: 'DELETE' }),
    getProfile: () => request('/api/utilisateurs/me'),
    saveProfile: (data) => request('/api/utilisateurs/me', { method: 'PUT', body: JSON.stringify(data) }),
  };
}
