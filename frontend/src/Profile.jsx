import React, { useEffect, useRef, useState } from 'react';

export function Profile({ api }) {
  const dialog = useRef(null);
  const active = useRef(false);
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [loaded, setLoaded] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [draft, setDraft] = useState({ nomAffiche: '', biographie: '', ville: '' });
  useEffect(() => () => { active.current = false; }, []);
  async function load() {
    setLoading(true); setLoaded(false); setError(''); setNotice('');
    try {
      const p = await api.getProfile();
      if (active.current) { setDraft({ nomAffiche: p.nomAffiche, biographie: p.biographie, ville: p.ville }); setLoaded(true); }
    } catch (e) { if (active.current) setError(e.message); }
    finally { if (active.current) setLoading(false); }
  }
  function open() { active.current = true; dialog.current.showModal(); load(); }
  function close() { active.current = false; dialog.current.close(); }
  async function save(e) {
    e.preventDefault();
    if (saving || !loaded) return;
    if (!draft.nomAffiche.trim()) { setError('Le nom affiché est obligatoire.'); return; }
    setSaving(true); setError(''); setNotice('');
    try {
      const p = await api.saveProfile({ nomAffiche: draft.nomAffiche.trim(), biographie: draft.biographie.trim(), ville: draft.ville.trim() });
      if (active.current) { setDraft({ nomAffiche: p.nomAffiche, biographie: p.biographie, ville: p.ville }); setNotice('Votre profil est enregistré.'); }
    } catch (e) { if (active.current) setError(e.message); }
    finally { setSaving(false); }
  }
  return <>
    <button className="quiet" onClick={open}>Mon profil</button>
    <dialog ref={dialog} aria-labelledby="profile-title" onCancel={e => { if (saving) e.preventDefault(); else active.current = false; }}>
      <p className="eyebrow">MON ESPACE</p><h2 id="profile-title">Mon profil</h2>
      <p className="muted">Personnalisez votre profil. Ces informations restent privées. Le nom affiché ne change pas votre identifiant de connexion.</p>
      {loading && <p role="status">Chargement du profil…</p>}
      {error && <p className="error" role="alert">{error}</p>}
      {notice && <p className="notice" role="status">{notice}</p>}
      {!loading && !loaded && <button className="quiet" onClick={load}>Réessayer le chargement</button>}
      {loaded && <form onSubmit={save}>
        <label htmlFor="profile-name">Nom affiché (obligatoire)</label><input id="profile-name" required maxLength={80} value={draft.nomAffiche} disabled={saving} onChange={e => setDraft({ ...draft, nomAffiche: e.target.value })}/>
        <label htmlFor="profile-bio">Biographie</label><textarea id="profile-bio" maxLength={1000} rows={4} value={draft.biographie} disabled={saving} onChange={e => setDraft({ ...draft, biographie: e.target.value })}/>
        <label htmlFor="profile-city">Ville</label><input id="profile-city" maxLength={100} value={draft.ville} disabled={saving} onChange={e => setDraft({ ...draft, ville: e.target.value })}/>
        <p className="hint">Biographie : 1000 caractères maximum. Ville : 100 caractères maximum.</p>
        <div className="dialog-actions"><button type="button" className="quiet" disabled={saving} onClick={close}>Fermer</button><button className="primary" disabled={saving}>{saving ? 'Enregistrement…' : 'Enregistrer mon profil'}</button></div>
      </form>}
      {!loaded && <div className="dialog-actions"><button className="quiet" onClick={close}>Fermer</button></div>}
    </dialog>
  </>;
}
