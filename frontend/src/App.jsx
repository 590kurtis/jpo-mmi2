import { useEffect, useState } from 'react'
import { Link, Navigate, NavLink, Route, Routes, useLocation } from 'react-router-dom'
import { useSession } from './session.jsx'
import { useDonnees } from './outils.jsx'
import Accueil from './pages/Accueil.jsx'
import Formation from './pages/Formation.jsx'
import Programme from './pages/Programme.jsx'
import Itineraire from './pages/Itineraire.jsx'
import Visite from './pages/Visite.jsx'
import Questionnaire from './pages/Questionnaire.jsx'
import { Connexion, Inscription } from './pages/Compte.jsx'
import QrCode from './pages/QrCode.jsx'
import Donnees from './pages/Donnees.jsx'
import Admin from './pages/Admin.jsx'

/** N'affiche la page que si l'utilisateur a le bon rôle. Le serveur vérifie aussi de son côté. */
function Reserve({ role, children }) {
  const { utilisateur, pret } = useSession()
  const { pathname } = useLocation()
  if (!pret) return null
  if (!utilisateur) return <Navigate to="/connexion" state={{ retour: pathname }} replace />
  if (utilisateur.role !== role) {
    return (
      <section className="page">
        <h1>Page réservée</h1>
        <p>{role === 'VISITEUR' ? "Cette page est destinée aux visiteurs inscrits. Vous êtes connecté en tant qu'administrateur." : "Cette page est destinée à l'administrateur."}</p>
        <Link to={role === 'VISITEUR' ? '/admin' : '/'}>{role === 'VISITEUR' ? "Aller à l'administration" : "Revenir à l'accueil"}</Link>
      </section>
    )
  }
  return children
}

// Nom de chaque page : sert au titre de l'onglet et au fil d'Ariane.
const PAGES = {
  '/formation': 'Formation',
  '/programme': 'Programme',
  '/visite': 'Visite 3D',
  '/itineraire': 'Mon itinéraire',
  '/avis': 'Mon avis',
  '/connexion': 'Se connecter',
  '/inscription': "S'inscrire",
  '/qr-code': 'QR code',
  '/donnees': 'Vos données',
  '/admin': 'Administration',
}

/** Dernière annonce de l'administrateur, relue toutes les 15 secondes. */
function Annonce() {
  const { donnees: annonces } = useDonnees('/annonces', 15)
  return (
    <div role="status">
      {annonces?.[0] && <p className="annonce"><strong>En direct</strong> {annonces[0].texte}</p>}
    </div>
  )
}

export default function App() {
  const { utilisateur, deconnecter } = useSession()
  const { pathname } = useLocation()
  const [menu, setMenu] = useState(false)
  const page = PAGES[pathname]
  useEffect(() => {
    setMenu(false)
    window.scrollTo(0, 0)
    document.title = page ? `${page} | JPO MMI` : 'JPO MMI | Université Gustave Eiffel'
  }, [pathname, page])

  const liens = [['/formation', 'Formation'], ['/programme', 'Programme'], ['/visite', 'Visite 3D']]
  if (utilisateur?.role === 'VISITEUR') liens.push(['/itineraire', 'Mon itinéraire'], ['/avis', 'Mon avis'])
  if (utilisateur?.role === 'ADMIN') liens.push(['/admin', 'Administration'])

  return (
    <>
      <header className="entete">
        <Link to="/" className="logo"><img src="/images/logo-universite.png" alt="Université Gustave Eiffel" width="720" height="149" /><span>JPO <b>MMI</b></span></Link>
        <button className="menu-bouton" aria-expanded={menu} onClick={() => setMenu(!menu)}>Menu</button>
        <nav className={menu ? 'ouvert' : ''} aria-label="Navigation principale">
          {liens.map(([vers, texte]) => <NavLink key={vers} to={vers}>{texte}</NavLink>)}
          {utilisateur
            ? <button className="lien" onClick={deconnecter}>Se déconnecter</button>
            : <><NavLink to="/connexion">Se connecter</NavLink><Link className="bouton petit" to="/inscription">S'inscrire</Link></>}
        </nav>
      </header>
      <Annonce />
      {page && <nav className="ariane" aria-label="Fil d'Ariane"><Link to="/">Accueil</Link> <span aria-hidden="true">›</span> <span aria-current="page">{page}</span></nav>}
      <main>
        <Routes>
          <Route path="/" element={<Accueil />} />
          <Route path="/formation" element={<Formation />} />
          <Route path="/programme" element={<Programme />} />
          <Route path="/visite" element={<Visite />} />
          <Route path="/connexion" element={<Connexion />} />
          <Route path="/inscription" element={<Inscription />} />
          <Route path="/qr-code" element={<QrCode />} />
          <Route path="/donnees" element={<Donnees />} />
          <Route path="/itineraire" element={<Reserve role="VISITEUR"><Itineraire /></Reserve>} />
          <Route path="/avis" element={<Reserve role="VISITEUR"><Questionnaire /></Reserve>} />
          <Route path="/admin" element={<Reserve role="ADMIN"><Admin /></Reserve>} />
          <Route path="*" element={<section className="page"><h1>Page introuvable</h1><Link to="/">Revenir à l'accueil</Link></section>} />
        </Routes>
      </main>
      <footer>
        <span>Département MMI, Université Gustave Eiffel</span>
        <a href="https://www.univ-gustave-eiffel.fr/plans-dacces" target="_blank" rel="noreferrer">Plan d'accès</a>
        <Link to="/qr-code">QR code</Link>
        <Link to="/donnees">Vos données</Link>
      </footer>
    </>
  )
}
