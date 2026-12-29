import { afterEach, expect, test, vi } from 'vitest'
import { api } from './api.js'

const repondre = (status, corps) => vi.stubGlobal('fetch', vi.fn(async () => ({
  status, ok: status < 400, json: async () => corps,
})))
afterEach(() => vi.unstubAllGlobals())

test('une modification renvoie le jeton CSRF reçu en cookie', async () => {
  document.cookie = 'XSRF-TOKEN=jeton123'
  repondre(204)
  await api.creer('/itineraire/3')
  const [adresse, options] = fetch.mock.calls[0]
  expect(adresse).toBe('/api/itineraire/3')
  expect(options.headers['X-XSRF-TOKEN']).toBe('jeton123')
})

test("le message d'erreur du serveur est transmis à la page", async () => {
  repondre(409, { message: 'Cet événement est complet' })
  await expect(api.creer('/itineraire/3')).rejects.toThrow('Cet événement est complet')
})

test('une session expirée invite à se reconnecter', async () => {
  repondre(401, null)
  await expect(api.lire('/itineraire')).rejects.toThrow('Connectez-vous')
})
