import React from 'react';
import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { Profile } from './Profile.jsx';
const profile = { nomAffiche: 'Alice', biographie: 'Livres', ville: 'Paris' };
function setup() {
  const api = { getProfile: vi.fn().mockResolvedValue(profile), saveProfile: vi.fn().mockImplementation(p => Promise.resolve(p)) };
  render(<Profile api={api}/>); fireEvent.click(screen.getByRole('button', { name: 'Mon profil' })); return api;
}
describe('Mon profil', () => {
  it('charge et enregistre le profil', async () => {
    const api = setup(); const name = await screen.findByLabelText('Nom affiché (obligatoire)');
    expect(name).toHaveValue('Alice');
    fireEvent.change(name, { target: { value: '  Alicia  ' } });
    fireEvent.click(screen.getByRole('button', { name: 'Enregistrer mon profil' }));
    await screen.findByText('Votre profil est enregistré.');
    expect(api.saveProfile).toHaveBeenCalledWith({ ...profile, nomAffiche: 'Alicia' });
  });
  it('ferme sans sauvegarder les modifications', async () => {
    const api = setup(); await screen.findByDisplayValue('Alice');
    fireEvent.click(screen.getByRole('button', { name: 'Fermer' }));
    expect(api.saveProfile).not.toHaveBeenCalled(); expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });
  it('conserve les modifications après un échec', async () => {
    const api = setup(); api.saveProfile.mockRejectedValue(new Error('Service indisponible'));
    const city = await screen.findByLabelText('Ville'); fireEvent.change(city, { target: { value: 'Lyon' } });
    fireEvent.click(screen.getByRole('button', { name: 'Enregistrer mon profil' }));
    expect(await screen.findByRole('alert')).toHaveTextContent('Service indisponible'); expect(city).toHaveValue('Lyon');
  });
  it('permet de réessayer après une erreur de chargement', async () => {
    const api = { getProfile: vi.fn().mockRejectedValueOnce(new Error('Indisponible')).mockResolvedValue(profile) };
    render(<Profile api={api}/>); fireEvent.click(screen.getByRole('button', { name: 'Mon profil' }));
    await screen.findByRole('alert'); fireEvent.click(screen.getByRole('button', { name: 'Réessayer le chargement' }));
    await screen.findByDisplayValue('Alice'); expect(api.getProfile).toHaveBeenCalledTimes(2);
  });
  it('refuse un nom contenant seulement des espaces', async () => {
    const api = setup(); const name = await screen.findByLabelText('Nom affiché (obligatoire)');
    fireEvent.change(name, { target: { value: '  ' } }); fireEvent.click(screen.getByRole('button', { name: 'Enregistrer mon profil' }));
    await waitFor(() => expect(screen.getByRole('alert')).toHaveTextContent('Le nom affiché est obligatoire.'));
    expect(api.saveProfile).not.toHaveBeenCalled();
  });
});
