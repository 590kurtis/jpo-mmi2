import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api.js'
import { heure, Message, useDonnees } from '../outils.jsx'
import { useSession } from '../session.jsx'

export default function Itineraire() {
  const { utilisateur, actualiser } = useSession()
  const { donnees: etapes, erreur, recharger } = useDonnees('/itineraire')
  const [probleme, setProbleme] = useState('')

  // Relit la session : l'inscription a pu être confirmée depuis la connexion.
  useEffect(() => { actualiser() }, [])

  async function retirer(id) {
    try { await api.supprimer('/itineraire/' + id); recharger() } catch (e) { setProbleme(e.message) }
  }

  return (
    <section className="page">
      <h1>L'itinéraire de {utilisateur.prenom}</h1>
      <p>{utilisateur.confirme ? 'Votre inscription est confirmée.' : "Votre inscription est enregistrée. L'organisateur la confirmera bientôt : revenez voir cette page."}</p>
      <Message erreur={erreur || probleme} />
      {etapes?.length === 0 && <p>Votre itinéraire est vide. <Link to="/programme">Choisissez vos étapes dans le programme.</Link></p>}
      <ol className="parcours">
        {etapes?.map((e) => (
          <li key={e.id}>
            <time>{heure(e.debut)}</time>
            <div>
              <strong>{e.titre}</strong>
              <span>{e.lieu}, jusqu'à {heure(e.fin)}</span>
              <button className="lien" onClick={() => retirer(e.id)}>Retirer</button>
            </div>
          </li>
        ))}
      </ol>
      {etapes?.length > 0 && <button className="bouton clair" onClick={() => window.print()}>Imprimer</button>}
    </section>
  )
}
