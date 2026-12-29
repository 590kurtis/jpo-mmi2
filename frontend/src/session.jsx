import { createContext, useContext, useEffect, useState } from 'react'
import { api } from './api.js'

// Partage l'utilisateur connecté entre toutes les pages.
const SessionContext = createContext(null)

export function SessionProvider({ children }) {
  const [utilisateur, setUtilisateur] = useState(null)
  const [pret, setPret] = useState(false)

  const actualiser = () => api.lire('/auth/moi').then(setUtilisateur).catch(() => {})

  // Au chargement, on demande au serveur si une session est déjà ouverte.
  useEffect(() => { actualiser().finally(() => setPret(true)) }, [])

  async function deconnecter() {
    await api.creer('/auth/deconnexion')
    setUtilisateur(null)
  }

  return (
    <SessionContext.Provider value={{ utilisateur, setUtilisateur, actualiser, deconnecter, pret }}>
      {children}
    </SessionContext.Provider>
  )
}

export const useSession = () => useContext(SessionContext)
