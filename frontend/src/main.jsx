import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import '@fontsource/barlow/400.css'
import '@fontsource/barlow/600.css'
import '@fontsource/barlow-semi-condensed/500.css'
import '@fontsource/barlow-semi-condensed/700.css'
import './index.css'
import ProvedorDaConta from './conta/ProvedorDaConta'
import Montador from './montador/Montador'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <ProvedorDaConta>
      <Montador />
    </ProvedorDaConta>
  </StrictMode>,
)
