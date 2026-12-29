import { Component, lazy, Suspense, useState, useSyncExternalStore } from 'react'
import Mural from './Mural'
import PcMontado from './PcMontado'

const Cena = lazy(() => import('../cena/Cena'))

const consulta = window.matchMedia('(max-width: 900px)')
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
const WEBGL = temWebgl()

// O PC montado em foto, com as peças ao lado, ou o modelo 3D, que só carrega se a pessoa pedir.
export default function Gabinete({ montagem, cor, aberto, onAbrir }) {
  const [em3d, setEm3d] = useState(false)
  const estreito = useSyncExternalStore(assinar, () => consulta.matches)
  const ligado = Boolean(montagem?.completa) && montagem.situacao !== 'INCOMPATIVEL'

  return (
    <section className={`palco ${ligado ? 'ligado' : ''}`} aria-label="Seu PC">
      {WEBGL && (
        <button type="button" className="botao-texto trocar-visao" onClick={() => setEm3d(v => !v)}>
          {em3d ? 'Ver as fotos' : 'Ver a montagem em 3D'}
        </button>
      )}
      {em3d ? (
        <div className="palco-3d">
          <SemQuebrar>
            <Suspense fallback={<p className="palco-recado">Preparando o PC em 3D...</p>}>
              <Cena montagem={montagem} ligado={ligado} cor={cor} aberto={aberto} onAbrir={onAbrir} estreito={estreito} />
            </Suspense>
          </SemQuebrar>
        </div>
      ) : (
        <div className="em-fotos">
          <PcMontado montagem={montagem} ligado={ligado} aberto={aberto} onAbrir={onAbrir} />
          <Mural montagem={montagem} aberto={aberto} onAbrir={onAbrir} />
        </div>
      )}
      <Veredito montagem={montagem} ligado={ligado} />
    </section>
  )
}

function SemImagem() {
  return <p className="palco-recado">Este navegador não conseguiu mostrar o PC em 3D. A escolha das peças funciona normalmente.</p>
}

// Se o 3D falhar, o resto da página continua de pé
class SemQuebrar extends Component {
  state = { falhou: false }

  static getDerivedStateFromError() {
    return { falhou: true }
  }

  render() {
    return this.state.falhou ? <SemImagem /> : this.props.children
  }
}

function Veredito({ montagem, ligado }) {
  if (!montagem) return null
  const { pecas, situacao, completa, problemas } = montagem
  let titulo = 'Combina até aqui'
  if (pecas.length === 0) titulo = 'Escolha a primeira peça'
  else if (situacao === 'INCOMPATIVEL') titulo = 'Essas peças não funcionam juntas'
  else if (ligado) titulo = situacao === 'COM_AVISOS' ? 'Ligou, com ressalvas' : 'Ligou! Tudo combina'
  else if (situacao === 'COM_AVISOS') titulo = 'Combina até aqui, com ressalvas'

  return (
    <div className="veredito" aria-live="polite">
      <h2 className={situacao}>{titulo}</h2>
      {!completa && situacao !== 'INCOMPATIVEL' && (
        <p>O PC liga quando todas as peças estiverem no lugar.</p>
      )}
      <ul>
        {problemas.map(p => (
          <li key={p.titulo} className={p.nivel}><strong>{p.titulo}.</strong> {p.mensagem}</li>
        ))}
      </ul>
    </div>
  )
}
