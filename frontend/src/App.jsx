import React, { useEffect, useRef, useState } from 'react';
import { Profile } from './Profile.jsx';

const date = new Intl.DateTimeFormat('fr-FR', { day: 'numeric', month: 'long', year: 'numeric' });
function House() {
  return <svg viewBox="0 0 220 220" fill="none" aria-hidden="true"><circle cx="110" cy="110" r="100" stroke="currentColor" strokeDasharray="2 7"/><path d="M39 184h142M61 184V97l49-49 49 49v87M48 109l62-63 62 63M139 76V47h17v46M96 184v-39a14 14 0 0 1 28 0v39M79 104h14v22H79zm48 0h14v22h-14z" stroke="currentColor" strokeWidth="2"/><path d="M110 72v20m-10-10h20M164 39a17 17 0 0 0 24 24 20 20 0 1 1-24-24" stroke="currentColor" strokeWidth="2"/><path d="m35 143 7-6 7 6m123-20 8-7 8 7" stroke="currentColor" strokeWidth="2"/></svg>;
}

export function App({ auth, api }) {
  const [user, setUser] = useState(null);
  const [authState, setAuthState] = useState('loading');
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [type, setType] = useState('');
  const [page, setPage] = useState(0);
  const [revision, setRevision] = useState(0);
  const [data, setData] = useState({ annonces: [], total: 0, totalPages: 0 });
  const [loading, setLoading] = useState(false);
  const [publishing, setPublishing] = useState(false);
  const [removing, setRemoving] = useState(false);
  const [selected, setSelected] = useState(null);
  const [formError, setFormError] = useState('');
  const [draft, setDraft] = useState({ titre: '', description: '', type: 'DON' });
  const publishDialog = useRef(null);
  const removeDialog = useRef(null);
  const moderator = user?.roles.includes('MODERATEUR');
  const member = moderator || user?.roles.includes('MEMBRE');

  useEffect(() => {
    let active = true;
    auth.init().then((u) => { if (active) { setUser(u); setAuthState('ready'); } })
      .catch(() => { if (active) { setAuthState('error'); setError('La connexion est indisponible. Vérifiez que le service d’identité est démarré, puis rechargez la page.'); } });
    return () => { active = false; };
  }, [auth]);

  useEffect(() => {
    if (!member) return;
    let active = true;
    setLoading(true); setError('');
    api.list(type, page).then((result) => { if (active) setData(result); })
      .catch((e) => { if (active) { setError(e.message); setData({ annonces: [], total: 0, totalPages: 0 }); } })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [member, type, page, revision, api]);

  async function connection(action) {
    try { await action(); } catch { setError('La connexion a échoué. Réessayez.'); }
  }
  function ouvrirPublication() { setFormError(''); publishDialog.current.showModal(); }
  async function publier(event) {
    event.preventDefault();
    if (publishing) return;
    if (!draft.titre.trim() || !draft.description.trim()) { setFormError('Renseignez un titre et une description.'); return; }
    setPublishing(true); setFormError('');
    try {
      await api.publish({ ...draft, titre: draft.titre.trim(), description: draft.description.trim() });
      setDraft({ titre: '', description: '', type: 'DON' }); publishDialog.current.close();
      setType(''); setPage(0); setRevision((n) => n + 1); setNotice('Votre annonce est publiée. Elle est visible par les membres.');
    } catch (e) { setFormError(e.message); } finally { setPublishing(false); }
  }
  async function retirer() {
    if (removing || !selected) return;
    setRemoving(true); setFormError('');
    try {
      await api.remove(selected.id); removeDialog.current.close(); setSelected(null);
      setPage(0); setRevision((n) => n + 1); setNotice('L’annonce a été retirée de la liste.');
    } catch (e) { setFormError(e.message); } finally { setRemoving(false); }
  }

  return <>
    <a className="skip" href="#contenu">Aller au contenu</a>
    <header className="header"><a className="brand" href="/" aria-label="La Petite Maison de l’Épouvante, accueil"><span className="brand-mark" aria-hidden="true">♧</span><span>LA PETITE MAISON<small>DE L’ÉPOUVANTE</small></span></a>
      <div className="account">{user && <span>{user.name}<small>{moderator ? 'Modérateur' : 'Membre'}</small></span>}
        {member && <Profile api={api} />}
        {authState === 'loading' ? <span role="status">Connexion en cours…</span> : user ? <button className="quiet" onClick={() => connection(auth.logout)}>Se déconnecter</button> : <button className="quiet" disabled={authState === 'error'} onClick={() => connection(auth.login)}>Se connecter</button>}
      </div>
    </header>
    <main id="contenu">
      <section className="hero"><div><p className="eyebrow">OBJETS ÉTRANGES · NOUVELLES HISTOIRES</p><h1>Le cabinet<br/>des <em>échanges.</em></h1><p className="intro">Les bonnes histoires méritent une seconde vie.<br/>Donnez, troquez et partagez vos trouvailles entre passionnés d’horreur et de fantastique.</p>
        {member ? <button className="primary" onClick={ouvrirPublication}><span aria-hidden="true">＋ </span>Publier une annonce</button> : <button className="primary" disabled={authState !== 'ready'} onClick={() => connection(auth.login)}>Entrer dans le cabinet</button>}
      </div><div className="hero-art"><House/><span>RIEN NE SE PERD.<br/>TOUT SE TRANSMET.</span></div></section>
      <div className="principles"><span>Des dons, sans contrepartie</span><span>Des trocs, entre passionnés</span><span>Un espace modéré</span></div>
      {notice && <div className="notice" role="status">{notice}<button className="quiet" aria-label="Fermer la notification" onClick={() => setNotice('')}>Fermer</button></div>}
      {error && <div className="error" role="alert">{error}<button className="quiet" onClick={() => authState === 'error' ? window.location.reload() : setRevision(n => n + 1)}>Réessayer</button></div>}
      <section className="list-section" aria-labelledby="annonces-title"><div className="section-heading"><div><p className="eyebrow">LA COLLECTION VIVANTE</p><h2 id="annonces-title">Les annonces</h2></div>{member && <span className="count">{loading ? 'Chargement…' : `${data.total} annonce${data.total > 1 ? 's' : ''}`}</span>}</div>
        {!user && <div className="empty"><span className="empty-symbol" aria-hidden="true">✧</span><h3>La porte est entrebâillée.</h3><p>Connectez-vous pour découvrir les dons et les trocs<br/>de la communauté, et proposer vos propres objets.</p><button className="quiet" disabled={authState !== 'ready'} onClick={() => connection(auth.login)}>Se connecter à mon compte</button></div>}
        {user && !member && <div className="empty"><h3>Votre compte n’a pas encore accès aux annonces.</h3><p>Un administrateur doit lui attribuer le rôle membre ou modérateur.</p></div>}
        {member && <><div className="filters" aria-label="Filtrer les annonces">{[['', 'Tout voir'], ['DON', 'Dons'], ['TROC', 'Trocs']].map(([value, label]) => <button key={value} aria-pressed={type === value} onClick={() => { setType(value); setPage(0); }}>{label}</button>)}</div>
          {loading ? <div className="empty" role="status">Ouverture du cabinet…</div> : !error && data.annonces.length === 0 ? <div className="empty"><span className="empty-symbol" aria-hidden="true">✧</span><h3>Une nouvelle histoire commence ici.</h3><p>Aucune annonce {type === 'DON' ? 'de don ' : type === 'TROC' ? 'de troc ' : ''}pour le moment.<br/>Proposez le premier objet de cette collection.</p><button className="quiet" onClick={ouvrirPublication}>Publier une annonce</button></div> : <div className="cards">{data.annonces.map(a => <article className="card" key={a.id}><div className="card-top"><span className={`tag ${a.type.toLowerCase()}`}>{a.type === 'DON' ? 'À donner' : 'À troquer'}</span><time dateTime={a.creeLe}>{date.format(new Date(a.creeLe))}</time></div><h3>{a.titre}</h3><p>{a.description}</p>{moderator && <button className="remove" onClick={() => { setSelected(a); setFormError(''); removeDialog.current.showModal(); }}>Retirer l’annonce<span className="sr-only"> : {a.titre}</span></button>}</article>)}</div>}
          {data.totalPages > 1 && <nav className="pagination" aria-label="Pages des annonces"><button className="quiet" disabled={page === 0 || loading} onClick={() => setPage(p => p - 1)}>Précédente</button><span>Page {page + 1} sur {data.totalPages}</span><button className="quiet" disabled={page + 1 >= data.totalPages || loading} onClick={() => setPage(p => p + 1)}>Suivante</button></nav>}
        </>}
      </section>
      <aside className="guidelines"><h2>Un peu de mystère.<br/>Beaucoup de respect.</h2><p>Décrivez honnêtement l’état de vos objets. Pour un troc, précisez ce que vous recherchez dans la description. Ne publiez pas de coordonnées personnelles : les annonces sont visibles par tous les membres.</p></aside>
    </main>
    <footer><span>La Petite Maison de l’Épouvante</span><span>Dons & trocs · Projet pédagogique</span></footer>
    <dialog ref={publishDialog} aria-labelledby="publish-title" onCancel={e => { if (publishing) e.preventDefault(); }}><form onSubmit={publier}><p className="eyebrow">UNE SECONDE VIE</p><h2 id="publish-title">Publier une annonce</h2><p className="muted">Tous les champs sont obligatoires.</p>
      <label htmlFor="titre">Titre de l’annonce</label><input id="titre" autoFocus required maxLength={120} value={draft.titre} onChange={e => setDraft({ ...draft, titre: e.target.value })} placeholder="Un roman, une affiche, un objet étrange…"/>
      <fieldset><legend>Je souhaite</legend>{[['DON', 'Donner'], ['TROC', 'Troquer']].map(([value, label]) => <label className="radio" key={value}><input type="radio" name="type" value={value} checked={draft.type === value} onChange={() => setDraft({ ...draft, type: value })}/>{label}</label>)}</fieldset>
      <label htmlFor="description">Description</label><textarea id="description" rows={5} required maxLength={3000} value={draft.description} onChange={e => setDraft({ ...draft, description: e.target.value })} placeholder="Présentez votre objet, son état et, pour un troc, ce que vous recherchez."/>
      <p className="hint">N’ajoutez ni adresse, ni téléphone, ni autre donnée personnelle.</p>{formError && <p className="error" role="alert">{formError}</p>}
      <div className="dialog-actions"><button type="button" className="quiet" disabled={publishing} onClick={() => publishDialog.current.close()}>Annuler</button><button className="primary" disabled={publishing}>{publishing ? 'Publication…' : 'Publier'}</button></div>
    </form></dialog>
    <dialog ref={removeDialog} aria-labelledby="remove-title" onCancel={e => { if (removing) e.preventDefault(); }}><p className="eyebrow">MODÉRATION</p><h2 id="remove-title">Retirer cette annonce ?</h2><p><strong>{selected?.titre}</strong> ne sera plus visible par les membres. Une trace du retrait sera conservée.</p>{formError && <p className="error" role="alert">{formError}</p>}<div className="dialog-actions"><button className="quiet" disabled={removing} onClick={() => removeDialog.current.close()}>Annuler</button><button className="danger" disabled={removing} onClick={retirer}>{removing ? 'Retrait…' : 'Confirmer le retrait'}</button></div></dialog>
  </>;
}
