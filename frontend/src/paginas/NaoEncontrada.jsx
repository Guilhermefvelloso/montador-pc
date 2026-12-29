import { Link } from 'react-router'
import PcMontado from '../montador/componentes/PcMontado'
import Rodape from '../componentes/Rodape'
import Topo from '../componentes/Topo'
import { useTitulo } from '../componentes/useTitulo'
import { caminhoDoMontador } from '../montador/ultimaMontagem'

export function NaoEncontrada() {
  return (
    <>
      <Topo />
      <main id="conteudo" tabIndex={-1}><ConteudoNaoEncontrado /></main>
      <Rodape />
    </>
  )
}

export function ConteudoNaoEncontrado() {
  useTitulo('Página não encontrada')
  return (
    <div className="tela-vazia">
      <div className="tela-vazia-foto"><PcMontado montagem={null} /></div>
      <div>
        <h1>Esta página não existe</h1>
        <p>O endereço pode ter sido digitado errado ou a página mudou de lugar.</p>
        <p className="acoes">
          <Link className="botao" to={caminhoDoMontador()}>Ir para o montador</Link>
          <Link className="link" to="/">Página inicial</Link>
        </p>
      </div>
    </div>
  )
}

// Erro de programação em alguma tela: melhor um caminho de volta do que uma página em branco
export function Quebrou() {
  return (
    <main className="tela-vazia so-texto">
      <div>
        <h1>Algo quebrou nesta tela</h1>
        <p>Recarregue a página. A sua montagem está no endereço e não se perde.</p>
        <p className="acoes">
          <button type="button" className="botao" onClick={() => window.location.reload()}>Recarregar</button>
          <a className="link" href="/">Página inicial</a>
        </p>
      </div>
    </main>
  )
}
