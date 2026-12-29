import { useCallback, useEffect, useState } from 'react'
import { api } from './api.js'

export const heure = (date) => new Date(date).toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' })
export const jour = (date) => new Date(date).toLocaleDateString('fr-FR', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })

export const BACS = ['Général', 'STI2D', 'STD2A', 'STMG', 'Autre technologique', 'Professionnel', 'Autre']
export const TRANSPORTS = ['Train', 'Bus', 'Voiture', 'Vélo', 'À pied', 'Autre']

/**
 * Charge des données depuis l'API ; recharger() relance la requête après une modification.
 * Avec intervalle (en secondes), les données se mettent à jour toutes seules.
 */
export function useDonnees(chemin, intervalle) {
  const [donnees, setDonnees] = useState(null)
  const [erreur, setErreur] = useState('')
  const recharger = useCallback(
    () => api.lire(chemin).then((d) => { setDonnees(d); setErreur('') }).catch((e) => setErreur(e.message)),
    [chemin],
  )
  useEffect(() => {
    recharger()
    if (!intervalle) return
    const minuteur = setInterval(recharger, intervalle * 1000)
    return () => clearInterval(minuteur) // arrête le minuteur quand on quitte la page
  }, [recharger, intervalle])
  return { donnees, erreur, recharger }
}

export function Message({ erreur, succes }) {
  if (erreur) return <p className="message erreur" role="alert">{erreur}</p>
  if (succes) return <p className="message succes" role="status">{succes}</p>
  return null
}

export function Champ({ label, aide, ...props }) {
  return (
    <label className="champ">
      <span>{label}</span>
      {props.type === 'textarea' ? <textarea {...props} type={undefined} /> : <input {...props} />}
      {aide && <small>{aide}</small>}
    </label>
  )
}

export function Liste({ label, options, ...props }) {
  return (
    <label className="champ">
      <span>{label}</span>
      <select {...props}>
        <option value="">Choisir</option>
        {options.map((o) => <option key={o}>{o}</option>)}
      </select>
    </label>
  )
}

/** Transforme un formulaire HTML en objet { nomDuChamp: valeur }. */
export const lireFormulaire = (evenement) => {
  evenement.preventDefault()
  return Object.fromEntries(new FormData(evenement.currentTarget))
}
