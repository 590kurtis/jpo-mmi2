import { useEffect, useState } from 'react'
import { Link, Navigate, NavLink, Route, Routes, useLocation } from 'react-router-dom'
import { useSession } from './session.jsx'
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
  if (utilisateur.role !== role) return <Navigate to="/" replace />
  return children
}

export default function App() {
  const { utilisateur, deconnecter } = useSession()
  const { pathname } = useLocation()
  const [menu, setMenu] = useState(false)
  useEffect(() => { setMenu(false); window.scrollTo(0, 0) }, [pathname])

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
        <Link to="/qr-code">QR code</Link>
        <Link to="/donnees">Vos données</Link>
      </footer>
    </>
  )
}
