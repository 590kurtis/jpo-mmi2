import { createRoot } from 'react-dom/client'
import { HashRouter } from 'react-router-dom'
import '@fontsource-variable/bricolage-grotesque'
import './style.css'
import App from './App.jsx'
import { SessionProvider } from './session.jsx'

createRoot(document.getElementById('root')).render(
  <HashRouter>
    <SessionProvider>
      <App />
    </SessionProvider>
  </HashRouter>,
)
