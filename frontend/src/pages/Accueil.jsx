import { useState } from 'react'
import { Link } from 'react-router-dom'
import { heure, jour, useDonnees } from '../outils.jsx'
import { useSession } from '../session.jsx'

const PUBLICS = {
  'Futurs étudiants': "Essayez un atelier, visitez les salles et posez vos questions aux étudiants. Votre itinéraire évite les horaires qui se chevauchent.",
  Parents: "Découvrez les cours, les locaux et les débouchés. Si vous ne pouvez pas venir, la visite 3D vous ouvre les portes du département.",
  Enseignants: "Retrouvez le programme et les documents de présentation pour préparer la visite avec vos élèves.",
}

// [lien, titre, description, tracé de l'icône]
const FONCTIONS = [
  ['/programme', 'Programme', 'Tous les horaires, les salles et les places restantes.', 'M4 6h16v14H4zM4 10h16M8 3v4M16 3v4'],
  ['/itineraire', 'Itinéraire', 'Vos étapes dans le bon ordre, à garder ou à imprimer.', 'M6 21a2 2 0 100-4 2 2 0 000 4zM18 7a2 2 0 100-4 2 2 0 000 4zM8 19h7a3.5 3.5 0 000-7H9a3.5 3.5 0 010-7h7'],
  ['/visite', 'Visite 3D', 'Les locaux du département, depuis votre écran.', 'M12 3l8 4.5v9L12 21l-8-4.5v-9zM12 12l8-4.5M12 12v9M12 12L4 7.5'],
  ['/avis', 'Votre avis', 'Quelques questions pour améliorer la prochaine journée.', 'M4 5h16v11H9l-5 4zM8 9h8M8 12h5'],
]

// Image affichée en entier, sur un fond flou tiré de la même image pour remplir le cadre
function ImageEntiere({ src, alt }) {
  return (
    <figure className="entiere">
      <img className="fond" src={src} alt="" aria-hidden="true" />
      <img src={src} alt={alt} />
    </figure>
  )
}

export default function Accueil() {
  const { utilisateur } = useSession()
  const { donnees: evenements } = useDonnees('/evenements')
  const [cible, setCible] = useState('Futurs étudiants')
  const premier = evenements?.[0]

  return (
    <>
      <section className="hero">
        <h1>Venez voir ce qu'on fabrique en MMI</h1>
        <p>Design, code, vidéo, 3D : une journée pour visiter, essayer et rencontrer les étudiants.</p>
        <div className="actions">
          {!utilisateur && <Link className="bouton" to="/inscription">M'inscrire à la JPO</Link>}
          {utilisateur?.role === 'VISITEUR' && <Link className="bouton" to="/itineraire">Voir mon itinéraire</Link>}
          <Link className="bouton clair" to="/visite">Visiter en 3D</Link>
        </div>
      </section>

      <div className="bandeau">
        <ImageEntiere src="/images/iut-batiment.jpg" alt="Façade de l'IUT de Marne-la-Vallée, site de Meaux" />
        <figure>
          <img src="/images/amphi-presentation.jpg" alt="Présentation de la formation dans un amphithéâtre de l'IUT" />
          {premier && <figcaption>{jour(premier.debut)}</figcaption>}
          {premier && (
            <div className="carte">
              <Link to="/programme"><small>Premier rendez-vous, {heure(premier.debut)}</small>{premier.titre}</Link>
            </div>
          )}
        </figure>
        <ImageEntiere src="/images/affiche-but-mmi.jpg" alt="Affiche du BUT MMI : création numérique, vidéo, design et développement web" />
      </div>

      <section className="page centre">
        <h2>Une journée pensée pour chaque visiteur</h2>
        <div className="publics">
          {Object.keys(PUBLICS).map((nom) => (
            <button key={nom} aria-pressed={cible === nom} onClick={() => setCible(nom)}>{nom}</button>
          ))}
        </div>
        <p aria-live="polite">{PUBLICS[cible]}</p>
      </section>

      <section className="page" style={{ paddingTop: 0 }}>
        <ul className="fonctions">
          {FONCTIONS.map(([lien, titre, texte, trace]) => (
            <li key={lien}>
              <Link to={lien}>
                <svg viewBox="0 0 24 24" aria-hidden="true"><path d={trace} /></svg>
                <strong>{titre}</strong>
                <span>{texte}</span>
              </Link>
            </li>
          ))}
        </ul>
      </section>
    </>
  )
}
