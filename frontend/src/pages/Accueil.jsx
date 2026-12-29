import { Link } from 'react-router-dom'
import { heure, jour, useDonnees } from '../outils.jsx'
import { useSession } from '../session.jsx'

export default function Accueil() {
  const { utilisateur } = useSession()
  const { donnees: evenements } = useDonnees('/evenements')
  const premier = evenements?.[0]

  return (
    <>
      <section className="hero">
        <div>
          <h1>Venez voir ce qu'on fabrique en MMI</h1>
          <p>Design, code, vidéo, 3D : une journée pour visiter les salles, essayer les ateliers et parler avec les étudiants.</p>
          <div className="actions">
            {!utilisateur && <Link className="bouton" to="/inscription">M'inscrire à la JPO</Link>}
            {utilisateur?.role === 'VISITEUR' && <Link className="bouton" to="/itineraire">Voir mon itinéraire</Link>}
            <Link className="bouton clair" to="/visite">Visiter en 3D</Link>
          </div>
        </div>
        {premier && <p className="date-jpo">{jour(premier.debut)}</p>}
      </section>

      <section className="page">
        <h2>Au programme</h2>
        <ul className="horaires">
          {evenements?.map((e) => (
            <li key={e.id}><time>{heure(e.debut)}</time><strong>{e.titre}</strong><span>{e.lieu}</span></li>
          ))}
        </ul>
        <Link to="/programme">Voir le détail et composer mon itinéraire</Link>
      </section>
    </>
  )
}
