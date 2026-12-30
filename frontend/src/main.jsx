import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { RouterProvider } from 'react-router/dom'
import '@fontsource-variable/archivo/standard.css'
import './estilos/base.css'
import './estilos/componentes.css'
import './estilos/pc.css'
import './estilos/montador.css'
import './estilos/vitrine.css'
import './estilos/paginas.css'
import './estilos/orcamento.css'
import './estilos/arranjo.css'
import './estilos/inicio.css'
import { roteador } from './App'
import ProvedorDaConta from './conta/ProvedorDaConta'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <ProvedorDaConta>
      <RouterProvider router={roteador} />
    </ProvedorDaConta>
  </StrictMode>,
)
