import { useEffect, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { api } from '../api.js'
import { Champ, heure, jour, lireFormulaire, Message, useDonnees } from '../outils.jsx'
import { useSession } from '../session.jsx'

function Avis({ evenementId, ouverts }) {
  const { utilisateur } = useSession()
  const { donnees: avis, erreur, recharger } = useDonnees(`/evenements/${evenementId}/commentaires`)
  const [probleme, setProbleme] = useState('')

  async function envoyer(e) {
    const formulaire = e.currentTarget
    const saisie = lireFormulaire(e)
    try {
      await api.creer(`/evenements/${evenementId}/commentaires`, { ...saisie, note: Number(saisie.note) })
      formulaire.reset()
      setProbleme('')
      recharger()
    } catch (err) { setProbleme(err.message) }
  }

  async function supprimer(id) {
    try { await api.supprimer('/admin/commentaires/' + id); recharger() } catch (err) { setProbleme(err.message) }
  }

  return (
    <div className="avis">
      <Message erreur={erreur || probleme} />
      {avis?.length === 0 && <p>Pas encore d'avis.</p>}
      {avis?.map((a) => (
        <p key={a.id}>
          <strong>{a.auteur}</strong>, {a.note}/5 : {a.texte}{' '}
          {utilisateur?.role === 'ADMIN' && <button className="lien" onClick={() => supprimer(a.id)}>Supprimer</button>}
        </p>
      ))}
      {utilisateur?.role === 'VISITEUR' && !ouverts && <p>Vous pourrez donner votre avis dès le début de l'événement.</p>}
      {utilisateur?.role === 'VISITEUR' && ouverts && (
        <form onSubmit={envoyer}>
          <Champ label="Votre avis" name="texte" type="textarea" required maxLength={500} rows={2} />
          <Champ label="Note sur 5" name="note" type="number" min={1} max={5} defaultValue={5} required />
          <button className="bouton petit">Publier mon avis</button>
        </form>
      )}
    </div>
  )
}

export default function Programme() {
  const { utilisateur } = useSession()
  const { donnees: evenements, erreur, recharger } = useDonnees('/evenements', 15) // places restantes en direct
  const [choisis, setChoisis] = useState([]) // ids des événements de l'itinéraire
  const [ouvert, setOuvert] = useState(null)
  const [probleme, setProbleme] = useState({}) // { id, texte }
  const bienvenue = useLocation().state?.bienvenue // on arrive de la page d'inscription
  const visiteur = utilisateur?.role === 'VISITEUR'

  useEffect(() => {
    if (visiteur) api.lire('/itineraire').then((l) => setChoisis(l.map((e) => e.id))).catch(() => {})
    else setChoisis([])
  }, [visiteur])

  async function basculer(id) {
    try {
      if (choisis.includes(id)) {
        await api.supprimer('/itineraire/' + id)
        setChoisis(choisis.filter((c) => c !== id))
      } else {
        await api.creer('/itineraire/' + id)
        setChoisis([...choisis, id])
      }
      setProbleme({})
      recharger() // met à jour le nombre de places
    } catch (err) { setProbleme({ id, texte: err.message }) }
  }

  return (
    <section className="page">
      <h1>Programme</h1>
      {evenements?.[0] && <p className="chapo">{jour(evenements[0].debut)}</p>}
      {!utilisateur && <p><Link to="/inscription">Inscrivez-vous</Link> pour réserver vos places et composer votre itinéraire.</p>}
      <Message erreur={erreur} succes={bienvenue && visiteur && `Merci ${utilisateur.prenom}, votre inscription est enregistrée. Choisissez maintenant vos étapes.`} />
      <div className="evenements">
        {evenements?.map((e) => {
          const choisi = choisis.includes(e.id)
          return (
            <article key={e.id} className={choisi ? 'choisi' : ''}>
              <p className="creneau"><b>{heure(e.debut)}</b><span>jusqu'à {heure(e.fin)}</span></p>
              <div>
                <h2>{e.titre}</h2>
                <p>{e.description}</p>
                <p className="infos">{e.lieu}, {e.placesRestantes > 0 ? `${e.placesRestantes} places restantes` : 'complet'}</p>
                <div className="actions">
                  {visiteur && (
                    <button className={choisi ? 'bouton petit clair' : 'bouton petit'} disabled={!choisi && e.placesRestantes === 0} onClick={() => basculer(e.id)}>
                      {choisi ? 'Retirer de mon itinéraire' : 'Ajouter à mon itinéraire'}
                    </button>
                  )}
                  <button className="lien" aria-expanded={ouvert === e.id} onClick={() => setOuvert(ouvert === e.id ? null : e.id)}>
                    {ouvert === e.id ? 'Masquer les avis' : 'Voir les avis'}
                  </button>
                </div>
                {probleme.id === e.id && <Message erreur={probleme.texte} />}
                {ouvert === e.id && <Avis evenementId={e.id} ouverts={e.avisOuverts} />}
              </div>
            </article>
          )
        })}
      </div>
    </section>
  )
}
