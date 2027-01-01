import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { movimentoReduzido } from '../componentes/aparencia'
import Contado from '../componentes/Contado'
import Credito from '../componentes/Credito'
import Foto from '../componentes/Foto'
import Topo from '../componentes/Topo'
import Vaga from '../componentes/Vaga'
import { useConta } from '../conta/conta'
import PcMontado from '../montador/componentes/PcMontado'
import { enderecoDe, selecaoDe } from '../montador/hooks/useSelecao'
import { luzesDe } from '../montador/luz'
import { brl, kitsDe, nomeComKits, TIPOS } from '../montador/tipos'
import { caminhoDoMontador, temMontagemAberta } from '../montador/ultimaMontagem'
import { useProfundidade } from './useProfundidade'

const ESPERA = 700 // antes da primeira peça, em ms
const PASSO = 400 // entre uma peça e outra
let jaMontou = false // a cena passa uma vez por visita

// Quantas peças já entraram. Depois da última vem mais um passo, que liga o PC.
function useMontando(total) {
  const [passo, setPasso] = useState(() => (jaMontou || movimentoReduzido() ? Infinity : 0))
  useEffect(() => {
    if (!total) return undefined
    if (passo > total) {
      jaMontou = true
      return undefined
    }
    const relogio = setTimeout(() => setPasso(p => p + 1), passo === 0 ? ESPERA : PASSO)
    return () => clearTimeout(relogio)
  }, [total, passo])
  return passo
}

// O site em uma cena: as peças de uma montagem de verdade entram na bancada, uma por vez, e o PC acende.
// Se a montagem não chegar, o PC aparece ligado e a bancada não aparece.
export default function Abertura({ pronta, falhou }) {
  const montagem = pronta?.montagem
  const pecas = montagem?.pecas ?? []
  const [fotoChegou, setFotoChegou] = useState(false)
  const passo = useMontando(fotoChegou ? pecas.length : 0)
  const [mostrada, setMostrada] = useState(null)
  const { area, fundo } = useProfundidade()
  const { conta } = useConta()
  const ligado = passo > pecas.length
  const luzes = montagem ? luzesDe({ ...montagem, pecas: pecas.slice(0, passo), completa: ligado }) : { acesas: [], ligado: falhou }

  return (
    <div ref={area} className="capa">
      <Topo sobreFoto />
      <main id="conteudo" tabIndex={-1} className="capa-texto no-preto">
        <h1>Monte seu PC sem comprar peça errada.</h1>
        <p>Escolha as peças e veja na hora se elas encaixam, quanto o PC consome e quanto custa.</p>
        <p className="acoes">
          <Link className="botao grande" to={caminhoDoMontador()}>{temMontagemAberta() ? 'Continuar minha montagem' : 'Montar meu PC'}</Link>
          <a className="link" href="#prontas">Ver montagens prontas</a>
        </p>
        {!conta && <p className={`capa-conta ${conta === null ? '' : 'esperando'}`}>Para guardar suas montagens, <Link to="/entrar">entre</Link> ou <Link to="/criar-conta">crie uma conta</Link>.</p>}
      </main>
      <div className="capa-pc">
        <div ref={fundo}><PcMontado {...luzes} vivo quieto={passo === Infinity} so={ligado ? mostrada : null} onPronto={() => setFotoChegou(true)} tamanhos="(max-width: 960px) 100vw, 900px" /></div>
      </div>
      <p className="capa-credito no-preto"><Credito nome="pc-montado" /></p>
      {!falhou && (
        <section className="fileira" aria-label="Uma montagem de exemplo" aria-busy={!montagem}>
          <ul>
            {TIPOS.filter(t => (montagem ? pecas.some(p => p.tipo === t.id) : t.id !== 'VENTOINHA')).map(t => {
              const lugar = pecas.findIndex(p => p.tipo === t.id)
              const peca = pecas[lugar]
              return (
                <li key={t.id} className={lugar >= 0 && lugar < passo ? 'posta' : ''}
                  onPointerEnter={() => setMostrada(t.id)} onPointerLeave={() => setMostrada(null)}>
                  <span className="fileira-foto"><Vaga tipo={t.id} />{peca && <Foto peca={peca} prioridade />}</span>
                  <span className="fileira-nome"><small>{t.nome}</small>{peca && nomeComKits(montagem, peca)}</span>
                </li>
              )
            })}
          </ul>
          <div className="fileira-conta">
            {montagem && (
              <>
                <strong className="preco"><Contado formato={brl} valor={ligado ? montagem.total : pecas.slice(0, passo).reduce((soma, p) => soma + p.preco * kitsDe(montagem, p), 0)} /></strong>
                <p className={ligado ? 'encaixou' : ''}>
                  {ligado ? <><strong>Tudo encaixa</strong> e consome {montagem.consumoWatts} W</> : passo === 0 ? 'Nenhuma peça ainda' : 'Encaixa até aqui'}
                </p>
                <Link className="link" to={`/montador${enderecoDe(selecaoDe(montagem))}`}>Abrir<span className="so-no-largo">&nbsp;esta montagem</span></Link>
              </>
            )}
          </div>
        </section>
      )}
    </div>
  )
}
