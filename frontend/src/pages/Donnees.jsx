import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api.js'
import { Message } from '../outils.jsx'
import { useSession } from '../session.jsx'

export default function Donnees() {
  const { utilisateur, setUtilisateur } = useSession()
  const [erreur, setErreur] = useState('')
  const aller = useNavigate()

  async function supprimer() {
    if (!window.confirm('Supprimer définitivement votre compte et toutes vos données ?')) return
    try {
      await api.supprimer('/auth/compte')
      setUtilisateur(null)
      aller('/')
    } catch (e) { setErreur(e.message) }
  }

  return (
    <section className="page">
      <h1>Vos données</h1>
      <p>Nous enregistrons votre nom, votre email, votre type de bac, votre distance et votre moyen de transport, ainsi que vos choix d'événements, vos réponses au questionnaire et vos avis.</p>
      <p>Elles servent uniquement à organiser la JPO et à établir des statistiques. Seul l'administrateur y a accès, sauf vos avis, publiés avec votre prénom.</p>
      <p>Votre mot de passe est chiffré : personne ne peut le lire. Le site n'utilise que les cookies nécessaires à la connexion.</p>
      <p>Vous pouvez supprimer votre compte et toutes vos données à tout moment.</p>
      <Message erreur={erreur} />
      {utilisateur?.role === 'VISITEUR' && <button className="bouton danger" onClick={supprimer}>Supprimer mon compte</button>}
    </section>
  )
}
