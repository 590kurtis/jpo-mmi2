import { Link } from 'react-router-dom'
import { useDonnees } from '../outils.jsx'

const COMPETENCES = [
  ['Comprendre', 'Analyser un public, un besoin, un usage.'],
  ['Concevoir', 'Imaginer une réponse et la mettre en forme.'],
  ['Exprimer', 'Créer des images, des textes, des vidéos, des animations.'],
  ['Développer', 'Programmer des sites, des applications et des dispositifs interactifs.'],
  ['Entreprendre', 'Mener un projet en équipe, du budget à la livraison.'],
]

export default function Formation() {
  const { donnees: ressources } = useDonnees('/ressources')
  return (
    <section className="page">
      <h1>La formation</h1>
      <p className="chapo">Le BUT Métiers du multimédia et de l'internet se prépare en trois ans après le bac. On y apprend autant à créer qu'à programmer.</p>
      <h2>Cinq compétences</h2>
      <dl className="competences">
        {COMPETENCES.map(([nom, texte]) => <div key={nom}><dt>{nom}</dt><dd>{texte}</dd></div>)}
      </dl>
      <h2>Parcours</h2>
      <dl className="competences">
        <div><dt>Développement web et dispositifs interactifs</dt><dd>Sites, applications et installations interactives. À Champs-sur-Marne et à Meaux.</dd></div>
        <div><dt>Création numérique</dt><dd>Design graphique, audiovisuel et production interactive. À Champs-sur-Marne.</dd></div>
      </dl>
      <h2>Les locaux</h2>
      <ul>
        <li>Salles informatiques PC et Mac, à Champs-sur-Marne</li>
        <li>Studio audiovisuel</li>
        <li>Salle de réalité virtuelle et augmentée, à Meaux</li>
      </ul>
      <p>Retrouvez les espaces du département dans la <Link to="/visite">visite 3D</Link>.</p>
      <h2>Et après ?</h2>
      <p>Les diplômés peuvent travailler dès la fin du BUT (développement web, design, audiovisuel, communication, gestion de projet) ou continuer en master, en école multimédia ou en école d'ingénieurs.</p>
      <h2>Documents</h2>
      {ressources?.length
        ? <ul>{ressources.map((r) => <li key={r.id}><a href={r.url} target="_blank" rel="noreferrer">{r.titre}</a> ({r.type})</li>)}</ul>
        : <p>Les brochures et vidéos seront bientôt en ligne.</p>}
    </section>
  )
}
