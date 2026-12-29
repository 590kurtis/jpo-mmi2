import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { api } from '../api.js'
import { BACS, Champ, lireFormulaire, Liste, Message, TRANSPORTS } from '../outils.jsx'
import { useSession } from '../session.jsx'

export function Connexion() {
  const { setUtilisateur } = useSession()
  const [erreur, setErreur] = useState('')
  const aller = useNavigate()
  const retour = useLocation().state?.retour

  async function envoyer(e) {
    try {
      const session = await api.creer('/auth/connexion', lireFormulaire(e))
      setUtilisateur(session)
      aller(retour || (session.role === 'ADMIN' ? '/admin' : '/programme'))
    } catch (err) { setErreur(err.message) }
  }

  return (
    <section className="page etroite">
      <h1>Se connecter</h1>
      <form onSubmit={envoyer}>
        <Champ label="Email ou identifiant" name="username" autoComplete="username" required />
        <Champ label="Mot de passe" name="motDePasse" type="password" autoComplete="current-password" required />
        <Message erreur={erreur} />
        <button className="bouton">Se connecter</button>
      </form>
      <p>Pas encore de compte ? <Link to="/inscription">S'inscrire à la JPO</Link></p>
    </section>
  )
}

export function Inscription() {
  const { setUtilisateur } = useSession()
  const [erreur, setErreur] = useState('')
  const aller = useNavigate()

  async function envoyer(e) {
    const { accord, ...saisie } = lireFormulaire(e)
    try {
      setUtilisateur(await api.creer('/auth/inscription', { ...saisie, distanceKm: Number(saisie.distanceKm) }))
      aller('/programme', { state: { bienvenue: true } })
    } catch (err) { setErreur(err.message) }
  }

  return (
    <section className="page etroite">
      <h1>S'inscrire à la JPO</h1>
      <form onSubmit={envoyer}>
        <div className="deux">
          <Champ label="Prénom" name="prenom" autoComplete="given-name" required maxLength={80} />
          <Champ label="Nom" name="nom" autoComplete="family-name" required maxLength={80} />
        </div>
        <Champ label="Email" name="email" type="email" autoComplete="email" required maxLength={150} />
        <Champ label="Mot de passe" name="motDePasse" type="password" autoComplete="new-password" required minLength={8} maxLength={72} aide="8 caractères minimum" />
        <Liste label="Type de bac" name="typeBac" options={BACS} required />
        <div className="deux">
          <Champ label="Distance (km)" name="distanceKm" type="number" min={0} max={20000} required />
          <Liste label="Transport" name="transport" options={TRANSPORTS} required />
        </div>
        <label className="choix"><input type="checkbox" name="accord" required /> <span>J'accepte que ces données servent à organiser la JPO (<Link to="/donnees">en savoir plus</Link>).</span></label>
        <Message erreur={erreur} />
        <button className="bouton">Valider mon inscription</button>
      </form>
    </section>
  )
}
