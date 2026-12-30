import { Component, lazy, Suspense, useSyncExternalStore } from 'react'
import { useNaTela } from '../../componentes/useNaTela'
import { CORES, useCorRgb } from '../hooks/useCorRgb'
import { estaLigado } from '../tipos'

const Cena = lazy(() => import('../cena/Cena'))

const consulta = window.matchMedia('(max-width: 1100px)')
const assinar = avisar => {
  consulta.addEventListener('change', avisar)
  return () => consulta.removeEventListener('change', avisar)
}

function temWebgl() {
  try {
    return Boolean(document.createElement('canvas').getContext('webgl2'))
  } catch {
    return false
  }
}
export const WEBGL = temWebgl()

// O modelo 3D é uma opção: só carrega quando a pessoa pede. A cor do RGB mora aqui dentro.
export default function Palco3D({ montagem, aberto, onAbrir }) {
  const [cor, setCor] = useCorRgb()
  const [palco, naTela] = useNaTela()
  const estreito = useSyncExternalStore(assinar, () => consulta.matches)
  return (
    <div ref={palco} className="palco-3d">
      <SemQuebrar>
        <Suspense fallback={<p className="palco-recado">Preparando o PC em 3D...</p>}>
          <Cena montagem={montagem} ligado={estaLigado(montagem)} cor={cor} aberto={aberto} onAbrir={onAbrir} estreito={estreito} naTela={naTela} />
        </Suspense>
      </SemQuebrar>
      <fieldset className="cores">
        <legend>Cor das luzes</legend>
        {CORES.map(c => (
          <label key={c.valor} style={{ '--cor': c.valor }} title={c.nome}>
            <input type="radio" name="cor" checked={cor === c.valor} onChange={() => setCor(c.valor)} />
            <span className="so-leitor">{c.nome}</span>
          </label>
        ))}
      </fieldset>
    </div>
  )
}

// Se o 3D falhar, o resto da página continua de pé
class SemQuebrar extends Component {
  state = { falhou: false }

  static getDerivedStateFromError() {
    return { falhou: true }
  }

  render() {
    if (!this.state.falhou) return this.props.children
    return <p className="palco-recado">Este navegador não conseguiu mostrar o PC em 3D. A escolha das peças funciona normalmente.</p>
  }
}
