import { useState } from 'react'
import { api } from '../api.js'
import { lireFormulaire, Message, useDonnees } from '../outils.jsx'

export default function Questionnaire() {
  const { donnees: questions, erreur } = useDonnees('/questions')
  const [probleme, setProbleme] = useState('')
  const [envoye, setEnvoye] = useState(false)

  async function envoyer(e) {
    const saisie = lireFormulaire(e) // { idQuestion: "idChoix" }
    const reponses = Object.fromEntries(Object.entries(saisie).map(([q, c]) => [q, Number(c)]))
    try {
      await api.creer('/questions/reponses', { reponses })
      setEnvoye(true)
    } catch (err) { setProbleme(err.message) }
  }

  return (
    <section className="page">
      <h1>Votre avis sur la journée</h1>
      {envoye ? <Message succes="Réponses enregistrées. Merci, elles aideront à préparer la prochaine JPO." /> : (
        <form onSubmit={envoyer}>
          <Message erreur={erreur} />
          {questions?.map((q) => (
            <fieldset key={q.id}>
              <legend>{q.intitule}</legend>
              {q.choix.map((c) => (
                <label key={c.id} className="choix"><input type="radio" name={q.id} value={c.id} required /> {c.libelle}</label>
              ))}
            </fieldset>
          ))}
          <Message erreur={probleme} />
          {questions && <button className="bouton">Envoyer mes réponses</button>}
        </form>
      )}
    </section>
  )
}
