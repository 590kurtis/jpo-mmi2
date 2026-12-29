import { useEffect, useState } from 'react'
import QRCode from 'qrcode'

export default function QrCode() {
  const adresse = window.location.origin // l'adresse où le site est hébergé
  const [image, setImage] = useState('')
  useEffect(() => { QRCode.toDataURL(adresse, { width: 640, margin: 2 }).then(setImage) }, [adresse])

  return (
    <section className="page etroite">
      <h1>QR code du site</h1>
      {image && <img className="qr" src={image} alt={`QR code vers ${adresse}`} />}
      <p>{adresse}</p>
      {image && <a className="bouton" href={image} download="qr-code-jpo.png">Télécharger l'image</a>}
    </section>
  )
}
