// Toutes les communications avec Spring Boot passent par ce fichier.

function lireCookie(nom) {
  const cookie = document.cookie.split('; ').find((c) => c.startsWith(nom + '='))
  return cookie ? decodeURIComponent(cookie.split('=')[1]) : ''
}

async function appeler(methode, chemin, donnees) {
  const options = { method: methode, headers: {} }
  if (methode !== 'GET') options.headers['X-XSRF-TOKEN'] = lireCookie('XSRF-TOKEN') // protection CSRF
  if (donnees !== undefined) {
    options.headers['Content-Type'] = 'application/json'
    options.body = JSON.stringify(donnees)
  }

  let reponse
  try {
    reponse = await fetch('/api' + chemin, options)
  } catch {
    throw new Error('Serveur injoignable. Vérifiez votre connexion et réessayez.')
  }
  if (reponse.status === 204) return null // succès sans contenu
  const corps = await reponse.json().catch(() => null)
  if (!reponse.ok) {
    if (reponse.status === 401 && chemin !== '/auth/connexion') throw new Error('Connectez-vous pour continuer.')
    throw new Error(corps?.message || 'Une erreur est survenue. Réessayez.')
  }
  return corps
}

export const api = {
  lire: (chemin) => appeler('GET', chemin),
  creer: (chemin, donnees) => appeler('POST', chemin, donnees),
  modifier: (chemin, donnees) => appeler('PUT', chemin, donnees),
  supprimer: (chemin) => appeler('DELETE', chemin),
}
