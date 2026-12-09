import { afterEach, describe, it, expect, vi } from 'vitest';
import { createApi } from './api.js';
afterEach(() => vi.unstubAllGlobals());
describe('Client API multi-services', () => {
  it('route les profils avec le jeton et le corps attendus', async () => {
    const fetch = vi.fn().mockResolvedValue({ ok: true, status: 200, json: async () => ({ nomAffiche: 'Alice' }) }); vi.stubGlobal('fetch', fetch);
    const api = createApi({ token: async () => 'jeton-test' });
    await api.getProfile(); expect(fetch.mock.calls[0][0]).toBe('/api/utilisateurs/me');
    await api.saveProfile({ nomAffiche: 'Alice' });
    expect(fetch.mock.calls[1][1]).toMatchObject({ method: 'PUT', body: '{"nomAffiche":"Alice"}', headers: { Authorization: 'Bearer jeton-test' } });
  });
  it('conserve les routes des annonces et gère le retrait sans corps', async () => {
    const fetch = vi.fn().mockResolvedValue({ ok: true, status: 204 }); vi.stubGlobal('fetch', fetch);
    const api = createApi({ token: async () => 'jeton-test' });
    await api.list('DON', 1); expect(fetch.mock.calls[0][0]).toBe('/api/annonces?page=1&taille=12&type=DON');
    await api.publish({ titre: 'Livre' }); expect(fetch.mock.calls[1][0]).toBe('/api/annonces');
    expect(await api.remove('id')).toBeNull(); expect(fetch.mock.calls[2][0]).toBe('/api/annonces/id');
  });
  it.each([401, 403, 400])('remonte une erreur HTTP %i', async status => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false, status, json: async () => ({ detail: 'Invalide' }) }));
    await expect(createApi({ token: async () => 'test' }).getProfile()).rejects.toThrow();
  });
  it('remonte une erreur réseau', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('Network')));
    await expect(createApi({ token: async () => 'test' }).getProfile()).rejects.toThrow('indisponible');
  });
});
