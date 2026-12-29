import { useState } from 'react'
import { api } from '../api.js'
import { BACS, Champ, heure, lireFormulaire, Liste, Message, TRANSPORTS, useDonnees } from '../outils.jsx'

function Barres({ titre, lignes }) {
  const max = Math.max(1, ...lignes.map((l) => l.total))
  return (
    <div className="barres">
      <h3>{titre}</h3>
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
        <span><b>{s.presents}</b> présents</span>
        <span><b>{s.noteMoyenne ? s.noteMoyenne.toFixed(1).replace('.', ',') : '–'}</b> note moyenne sur 5</span>
      </p>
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
        <a className="bouton petit clair" href="/api/admin/presents.csv">Exporter les présents</a>
      </div>
      <Message erreur={erreur || probleme} />
      {edite && (
        <form key={edite.id} className="edition" onSubmit={(e) => { const s = lireFormulaire(e); enregistrer({ ...edite, ...s, distanceKm: Number(s.distanceKm) }) }}>
          <h3>Modifier {edite.prenom} {edite.nom}</h3>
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
          <thead><tr><th>Présent</th><th>Nom</th><th>Email</th><th>Bac</th><th>Distance</th><th>Transport</th><th>Actions</th></tr></thead>
          <tbody>
            {liste?.map((p) => (
              <tr key={p.id}>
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

/** Sert aux événements et aux ressources : même logique, champs différents. */
function Contenus({ chemin, nouveau, champs, preparer = (s) => s, resume }) {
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
        <h3>{edite.id ? 'Modifier' : nouveau}</h3>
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
            <span><strong>{x.titre}</strong><br />{resume(x)}</span>
            <span><button className="lien" onClick={() => setEdite(x)}>Modifier</button>{' '}
              <button className="lien" onClick={() => window.confirm(`Supprimer « ${x.titre} » ?`) && executer(() => api.supprimer(`${chemin}/${x.id}`))}>Supprimer</button></span>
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
