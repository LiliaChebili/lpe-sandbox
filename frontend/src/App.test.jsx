import React from 'react';
import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { App } from './App.jsx';

const annonce = { id: 'a1', titre: 'Dracula', description: 'Un roman en bon état', type: 'DON', creeLe: '2026-12-08T10:00:00Z' };
function setup(role = 'MEMBRE') {
  const auth = { init: vi.fn().mockResolvedValue(role ? { name: 'lecteur', roles: [role] } : null), login: vi.fn(), logout: vi.fn() };
  const api = { list: vi.fn().mockResolvedValue({ annonces: [annonce], total: 1, totalPages: 1 }), publish: vi.fn().mockResolvedValue(annonce), remove: vi.fn().mockResolvedValue(null) };
  render(<App auth={auth} api={api}/>); return { auth, api };
}
describe('Parcours annonces', () => {
  it('invite le visiteur à se connecter sans charger de données privées', async () => {
    const { api, auth } = setup(null);
    await waitFor(() => expect(screen.getByRole('button', { name: 'Entrer dans le cabinet' })).toBeEnabled());
    fireEvent.click(screen.getByRole('button', { name: 'Entrer dans le cabinet' }));
    expect(auth.login).toHaveBeenCalled(); expect(api.list).not.toHaveBeenCalled();
  });
  it('affiche les annonces et transmet le filtre choisi', async () => {
    const { api } = setup(); await screen.findByText('Dracula');
    expect(screen.queryByRole('button', { name: /Retirer l’annonce/ })).not.toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'Trocs' }));
    await waitFor(() => expect(api.list).toHaveBeenLastCalledWith('TROC', 0));
  });
  it('publie et actualise la liste après validation', async () => {
    const { api } = setup(); await screen.findByText('Dracula');
    fireEvent.click(screen.getByRole('button', { name: /Publier une annonce/ }));
    fireEvent.change(screen.getByLabelText('Titre de l’annonce'), { target: { value: '  Affiche  ' } });
    fireEvent.change(screen.getByLabelText('Description'), { target: { value: '  Une affiche ancienne  ' } });
    fireEvent.click(screen.getByRole('button', { name: 'Publier', exact: true }));
    await screen.findByText(/Votre annonce est publiée/);
    expect(api.publish).toHaveBeenCalledWith({ titre: 'Affiche', description: 'Une affiche ancienne', type: 'DON' });
    expect(api.list).toHaveBeenCalledTimes(2);
  });
  it('demande confirmation au modérateur avant le retrait', async () => {
    const { api } = setup('MODERATEUR'); await screen.findByText('Dracula');
    fireEvent.click(screen.getByRole('button', { name: /Retirer l’annonce/ }));
    expect(api.remove).not.toHaveBeenCalled();
    fireEvent.click(screen.getByRole('button', { name: 'Confirmer le retrait' }));
    await screen.findByText('L’annonce a été retirée de la liste.'); expect(api.remove).toHaveBeenCalledWith('a1');
  });
  it('conserve le formulaire lorsque la publication échoue', async () => {
    const { api } = setup(); api.publish.mockRejectedValue(new Error('Service indisponible'));
    await screen.findByText('Dracula'); fireEvent.click(screen.getByRole('button', { name: /Publier une annonce/ }));
    fireEvent.change(screen.getByLabelText('Titre de l’annonce'), { target: { value: 'Livre' } });
    fireEvent.change(screen.getByLabelText('Description'), { target: { value: 'Bon état' } });
    fireEvent.click(screen.getByRole('button', { name: 'Publier', exact: true }));
    expect(await screen.findByRole('alert')).toHaveTextContent('Service indisponible');
    expect(screen.getByLabelText('Titre de l’annonce')).toHaveValue('Livre');
  });
});
