export default function Visite() {
  return (
    <section className="page large">
      <h1>Visite 3D</h1>
      <p>Explorez les locaux du département depuis votre écran.</p>
      {/* L'export WebGL de Unity se trouve dans frontend/public/visite */}
      <iframe className="visite" src="/visite/index.html" title="Visite virtuelle du département MMI" allow="fullscreen; xr-spatial-tracking" allowFullScreen />
      <p><a href="/visite/index.html" target="_blank" rel="noreferrer">Ouvrir la visite en plein écran</a></p>
    </section>
  )
}
