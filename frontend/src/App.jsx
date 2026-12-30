import { useEffect, useRef } from 'react'
import { createBrowserRouter, Outlet, ScrollRestoration, useLocation } from 'react-router'
import { movimentoReduzido } from './componentes/aparencia'
import { fecharAntigo } from './componentes/recado'
import RecadoNaTela from './componentes/RecadoNaTela'
import Bancada from './montador/Bancada'
import Montador from './montador/Montador'
import PaginaDaPeca from './montador/PaginaDaPeca'
import Vitrine from './montador/Vitrine'
import Configuracoes from './paginas/Configuracoes'
import Creditos from './paginas/Creditos'
import Entrar from './paginas/Entrar'
import Inicio from './paginas/Inicio'
import MinhasMontagens from './paginas/MinhasMontagens'
import { NaoEncontrada, Quebrou } from './paginas/NaoEncontrada'
import PorOrcamento from './paginas/PorOrcamento'

// Tela nova: acrescente aqui e no Paginas.java, para o endereço também abrir direto pelo Java.
export const roteador = createBrowserRouter([
  {
    element: <Site />,
    errorElement: <Quebrou />,
    children: [
      { path: '/', element: <Inicio /> },
      {
        path: '/montador',
        element: <Montador />,
        children: [
          { index: true, element: <Bancada /> },
          { path: ':tipo', element: <Vitrine /> },
          { path: ':tipo/:codigo', element: <PaginaDaPeca /> },
        ],
      },
      { path: '/por-orcamento', element: <PorOrcamento /> },
      { path: '/entrar', element: <Entrar /> },
      { path: '/criar-conta', element: <Entrar criando /> },
      { path: '/minhas-montagens', element: <MinhasMontagens /> },
      { path: '/configuracoes', element: <Configuracoes /> },
      { path: '/creditos', element: <Creditos /> },
      { path: '*', element: <NaoEncontrada /> },
    ],
  },
])

// Toda troca de tela passa por aqui, seja por link ou pelo código. A mesma tela com outro endereço, como
// escolher uma peça, muda na hora. Navegador sem View Transitions ignora o pedido.
const { navigate } = roteador
roteador.navigate = (para, opcoes) => {
  const caminho = typeof para === 'string' ? para.split(/[?#]/)[0] : para?.pathname
  const outraTela = Boolean(caminho) && caminho !== roteador.state.location.pathname
  return navigate(para, { ...opcoes, viewTransition: outraTela && !movimentoReduzido() })
}

function Site() {
  const { pathname } = useLocation()
  const anterior = useRef(pathname)

  // Trocou de tela: o foco vai para o conteúdo novo, senão o teclado e o leitor de tela ficam perdidos.
  // Quando a tela já escolheu um campo, como no login, fica nele.
  useEffect(() => {
    if (anterior.current === pathname) return
    anterior.current = pathname
    fecharAntigo()
    const conteudo = document.querySelector('main')
    if (!conteudo?.contains(document.activeElement)) conteudo?.focus({ preventScroll: true })
  }, [pathname])

  return (
    <>
      <a className="pular-para" href="#conteudo">Ir para o conteúdo</a>
      <Outlet />
      <RecadoNaTela />
      <ScrollRestoration getKey={lugar => lugar.pathname} />
    </>
  )
}
