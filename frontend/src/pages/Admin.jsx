import { useState } from 'react'
import { api } from '../api.js'
import { BACS, Champ, heure, lireFormulaire, Liste, Message, TRANSPORTS, useDonnees } from '../outils.jsx'
import { useSession } from '../session.jsx'

function Barres({ titre, lignes }) {
  const max = Math.max(1, ...lignes.map((l) => l.total))
  return (
    <div className="barres">
      <h2>{titre}</h2>
      {lignes.length === 0 && <p>Pas encore de données.</p>}
      {lignes.map((l) => (
        <div key={l.libelle} className="barre">
          <span>{l.libelle}</span>
          <i style={{ width: `${(l.total / max) * 100}%` }} />
          <b>{l.total}</b>
        </div>
      ))}
    </div>
  )
}

function Statistiques() {
  const { donnees: s, erreur } = useDonnees('/admin/statistiques')
  if (!s) return <Message erreur={erreur} />
  return (
    <>
      <p className="chiffres">
        <span><b>{s.inscrits}</b> inscrits</span>
        <span><b>{s.confirmes}</b> confirmés</span>
        <span><b>{s.presents}</b> présents</span>
        <span><b>{s.noteMoyenne ? s.noteMoyenne.toFixed(1).replace('.', ',') : '–'}</b> note moyenne sur 5</span>
      </p>
      <a className="bouton petit clair" href="/api/admin/rapport.csv">Exporter le rapport</a>
      <div className="grille">
        <Barres titre="Réservations par événement" lignes={s.parEvenement} />
        <Barres titre="Type de bac" lignes={s.parBac} />
        <Barres titre="Transport" lignes={s.parTransport} />
        <Barres titre="Distance" lignes={s.parDistance} />
        {s.qcm.map((q) => <Barres key={q.intitule} titre={q.intitule} lignes={q.resultats} />)}
      </div>
    </>
  )
}

function Participants() {
  const [recherche, setRecherche] = useState('')
  const [edite, setEdite] = useState(null)
  const [probleme, setProbleme] = useState('')
  const { donnees: liste, erreur, recharger } = useDonnees('/admin/participants?recherche=' + encodeURIComponent(recherche))

  async function executer(action) {
    try { await action(); setProbleme(''); setEdite(null); recharger() } catch (e) { setProbleme(e.message) }
  }
  const enregistrer = (p) => executer(() => api.modifier('/admin/participants/' + p.id, p))
  const supprimer = (p) => window.confirm(`Supprimer ${p.prenom} ${p.nom} et toutes ses données ?`)
    && executer(() => api.supprimer('/admin/participants/' + p.id))

  return (
    <>
      <div className="barre-outils">
        <Champ label="Rechercher" type="search" placeholder="Nom ou email" value={recherche} onChange={(e) => setRecherche(e.target.value)} />
        <div className="actions">
          <button className="bouton petit clair" onClick={() => executer(() => api.creer('/admin/participants/confirmation'))}>Tout confirmer</button>
          <a className="bouton petit clair" href="/api/admin/presents.csv">Exporter les présents</a>
        </div>
      </div>
      <Message erreur={erreur || probleme} />
      {edite && (
        <form key={edite.id} className="edition" onSubmit={(e) => { const s = lireFormulaire(e); enregistrer({ ...edite, ...s, distanceKm: Number(s.distanceKm) }) }}>
          <h2>Modifier {edite.prenom} {edite.nom}</h2>
          <Champ label="Prénom" name="prenom" defaultValue={edite.prenom} required />
          <Champ label="Nom" name="nom" defaultValue={edite.nom} required />
          <Champ label="Email" name="email" type="email" defaultValue={edite.email} required />
          <Liste label="Type de bac" name="typeBac" options={BACS} defaultValue={edite.typeBac} required />
          <Champ label="Distance (km)" name="distanceKm" type="number" min={0} defaultValue={edite.distanceKm} required />
          <Liste label="Transport" name="transport" options={TRANSPORTS} defaultValue={edite.transport} required />
          <div className="actions"><button className="bouton petit">Enregistrer</button><button type="button" className="lien" onClick={() => setEdite(null)}>Annuler</button></div>
        </form>
      )}
      <div className="tableau">
        <table>
          <thead><tr><th>Confirmé</th><th>Présent</th><th>Nom</th><th>Email</th><th>Bac</th><th>Distance</th><th>Transport</th><th>Actions</th></tr></thead>
          <tbody>
            {liste?.map((p) => (
              <tr key={p.id}>
                <td><input type="checkbox" aria-label={`Inscription de ${p.prenom} ${p.nom} confirmée`} checked={p.confirme} onChange={() => enregistrer({ ...p, confirme: !p.confirme })} /></td>
                <td><input type="checkbox" aria-label={`${p.prenom} ${p.nom} est présent`} checked={p.present} onChange={() => enregistrer({ ...p, present: !p.present })} /></td>
                <td>{p.nom} {p.prenom}</td><td>{p.email}</td><td>{p.typeBac}</td><td>{p.distanceKm} km</td><td>{p.transport}</td>
                <td><button className="lien" onClick={() => setEdite(p)}>Modifier</button> <button className="lien" onClick={() => supprimer(p)}>Supprimer</button></td>
              </tr>
            ))}
          </tbody>
        </table>
        {liste?.length === 0 && <p>Aucun participant trouvé.</p>}
      </div>
    </>
  )
}

/**
 * Sert aux événements, ressources, questions et annonces : même logique, champs différents.
 * preparer : du formulaire vers l'API ; remplir : de l'API vers le formulaire.
 */
function Contenus({ chemin, nouveau, champs, titre = (x) => x.titre, resume, preparer = (s) => s, remplir = (x) => x }) {
  const { donnees: liste, erreur, recharger } = useDonnees(chemin)
  const [edite, setEdite] = useState({})
  const [version, setVersion] = useState(0) // change pour vider le formulaire après un enregistrement
  const [probleme, setProbleme] = useState('')

  async function executer(action) {
    try { await action(); setProbleme(''); setEdite({}); setVersion(version + 1); recharger() } catch (e) { setProbleme(e.message) }
  }
  function envoyer(e) {
    const saisie = preparer(lireFormulaire(e))
    executer(() => (edite.id ? api.modifier(`${chemin}/${edite.id}`, saisie) : api.creer(chemin, saisie)))
  }

  return (
    <div className="contenus">
      <form key={`${edite.id}-${version}`} className="edition" onSubmit={envoyer}>
        <h2>{edite.id ? 'Modifier' : nouveau}</h2>
        {champs.map((c) => c.options
          ? <Liste key={c.name} {...c} defaultValue={edite[c.name] ?? ''} required />
          : <Champ key={c.name} {...c} defaultValue={c.type === 'datetime-local' ? edite[c.name]?.slice(0, 16) : edite[c.name]} required />)}
        <Message erreur={erreur || probleme} />
        <div className="actions">
          <button className="bouton petit">Enregistrer</button>
          {edite.id && <button type="button" className="lien" onClick={() => setEdite({})}>Annuler</button>}
        </div>
      </form>
      <ul className="lignes">
        {liste?.map((x) => (
          <li key={x.id}>
            <span><strong>{titre(x)}</strong><br />{resume(x)}</span>
            <span><button className="lien" onClick={() => setEdite(remplir(x))}>Modifier</button>{' '}
              <button className="lien" onClick={() => window.confirm(`Supprimer « ${titre(x)} » ?`) && executer(() => api.supprimer(`${chemin}/${x.id}`))}>Supprimer</button></span>
          </li>
        ))}
      </ul>
    </div>
  )
}

function Comptes() {
  const { utilisateur } = useSession()
  const { donnees: comptes, erreur, recharger } = useDonnees('/admin/comptes')
  const [probleme, setProbleme] = useState('')

  async function executer(action) {
    try { await action(); setProbleme(''); recharger() } catch (e) { setProbleme(e.message) }
  }
  function creer(e) {
    const formulaire = e.currentTarget
    const saisie = lireFormulaire(e)
    executer(async () => { await api.creer('/admin/comptes', saisie); formulaire.reset() })
  }
  const changerRole = (c, role) => window.confirm(`Donner le rôle ${role === 'ADMIN' ? 'administrateur' : 'visiteur'} à ${c.username} ?`)
    && executer(() => api.modifier('/admin/comptes/' + c.id, { role }))

  return (
    <div className="contenus">
      <form className="edition" onSubmit={creer}>
        <h2>Nouvel administrateur</h2>
        <Champ label="Identifiant" name="username" autoComplete="off" required minLength={3} maxLength={150} />
        <Champ label="Mot de passe" name="motDePasse" type="password" autoComplete="new-password" required minLength={8} maxLength={72} aide="8 caractères minimum" />
        <Message erreur={erreur || probleme} />
        <button className="bouton petit">Créer le compte</button>
      </form>
      <ul className="lignes">
        {comptes?.map((c) => (
          <li key={c.id}>
            <span><strong>{c.username}</strong><br />{c.role === 'ADMIN' ? 'Administrateur' : 'Visiteur'}{c.username === utilisateur.username && ' (vous)'}</span>
            {c.username !== utilisateur.username && (
              <span>
                <button className="lien" onClick={() => changerRole(c, c.role === 'ADMIN' ? 'VISITEUR' : 'ADMIN')}>{c.role === 'ADMIN' ? 'Rendre visiteur' : 'Rendre administrateur'}</button>{' '}
                {c.role === 'ADMIN' && <button className="lien" onClick={() => window.confirm(`Supprimer le compte ${c.username} ?`) && executer(() => api.supprimer('/admin/comptes/' + c.id))}>Supprimer</button>}
              </span>
            )}
          </li>
        ))}
      </ul>
    </div>
  )
}

const ONGLETS = {
  Statistiques: <Statistiques />,
  Participants: <Participants />,
  Événements: (
    <Contenus key="e" chemin="/evenements" nouveau="Nouvel événement" preparer={(s) => ({ ...s, places: Number(s.places) })}
      resume={(e) => `${heure(e.debut)} à ${heure(e.fin)}, ${e.lieu}, ${e.placesRestantes}/${e.places} places libres`}
      champs={[
        { name: 'titre', label: 'Titre', maxLength: 120 },
        { name: 'description', label: 'Description', type: 'textarea', rows: 3, maxLength: 1000 },
        { name: 'lieu', label: 'Lieu', maxLength: 120 },
        { name: 'debut', label: 'Début', type: 'datetime-local' },
        { name: 'fin', label: 'Fin', type: 'datetime-local' },
        { name: 'places', label: 'Nombre de places', type: 'number', min: 1 },
      ]} />
  ),
  Ressources: (
    <Contenus key="r" chemin="/ressources" nouveau="Nouvelle ressource" resume={(r) => r.type}
      champs={[
        { name: 'titre', label: 'Titre', maxLength: 120 },
        { name: 'type', label: 'Type', options: ['Vidéo', 'Affiche', 'Brochure', 'Autre'] },
        { name: 'url', label: 'Adresse du document', type: 'url', placeholder: 'https://' },
      ]} />
  ),
  Questionnaire: (
    <Contenus key="q" chemin="/questions" nouveau="Nouvelle question" titre={(q) => q.intitule}
      resume={(q) => q.choix.map((c) => c.libelle).join(', ')}
      preparer={(s) => ({ ...s, choix: s.choix.split('\n').map((l) => l.trim()).filter(Boolean) })}
      remplir={(q) => ({ ...q, choix: q.choix.map((c) => c.libelle).join('\n') })}
      champs={[
        { name: 'intitule', label: 'Question', maxLength: 250 },
        { name: 'choix', label: 'Réponses possibles', type: 'textarea', rows: 5, aide: 'Une réponse par ligne, 2 minimum' },
      ]} />
  ),
  Annonces: (
    <Contenus key="a" chemin="/annonces" nouveau="Nouvelle annonce en direct" titre={(a) => a.texte}
      resume={(a) => `Publiée à ${heure(a.date)}`}
      champs={[{ name: 'texte', label: 'Message', maxLength: 250, aide: 'La plus récente apparaît en haut du site en moins de 15 secondes.' }]} />
  ),
  Comptes: <Comptes />,
}

export default function Admin() {
  const [onglet, setOnglet] = useState('Statistiques')
  return (
    <section className="page large">
      <h1>Administration</h1>
      <div className="onglets">
        {Object.keys(ONGLETS).map((nom) => <button key={nom} aria-pressed={onglet === nom} onClick={() => setOnglet(nom)}>{nom}</button>)}
      </div>
      {ONGLETS[onglet]}
    </section>
  )
}
