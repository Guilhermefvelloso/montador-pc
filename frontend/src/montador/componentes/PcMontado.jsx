import { useEffect, useLayoutEffect, useState } from 'react'
import { useMovimentoReduzido } from '../../componentes/aparencia'
import { fotoDe } from '../../componentes/Foto'
import { LUGARES } from '../lugares'
import { MASCARAS, ORDEM_DE_LIGAR } from '../luz'
import { tipoPorId } from '../tipos'
import { faltaPousar } from '../voo'
import Ondas from './Ondas'

const fontes = nome => `${fotoDe(`${nome}-600`)} 600w, ${fotoDe(`${nome}-1200`)} 1200w, ${fotoDe(nome)} 1800w`
const LIGADO = { src: fotoDe('pc-montado'), srcSet: fontes('pc-montado') }
const DESLIGADO = { src: fotoDe('pc-desligado'), srcSet: fontes('pc-desligado') }

// De baixo para cima: o que fica por cima recebe o clique
const CAMADAS = ['GABINETE', 'PLACA_MAE', 'FONTE', 'ARMAZENAMENTO', 'PLACA_DE_VIDEO', 'VENTOINHA', 'PROCESSADOR', 'MEMORIA'].map(tipoPorId)

// O que já acendeu e qual PC já ligou nesta visita: trocar de tela não pode repetir a cena
let jaAcenderam = new Set()
let jaLigou = ''

const chaveDe = ({ tipo, codigo }) => `${tipo}:${codigo}`

// Foto real de um PC aberto. Ela começa desligada, e cada parte acende quando a peça é escolhida.
// acesas: [{ tipo, codigo }]. partida: com o PC completo, ele liga do zero, na ordem da energia.
// vivo: ligado, as luzes mudam de cor. conflito: as partes que não encaixam entre si.
// foco: a parte que a vitrine mostra de perto. apontado: a parte da chamada sob o mouse. so: apaga as outras.
export default function PcMontado({
  acesas = [], ligado = false, partida = false, quieto = false, vivo = false, conflito = [], foco, apontado, so, onApontar, onAbrir, onPronto, tamanhos = '100vw',
}) {
  const [falhou, setFalhou] = useState(false)
  const [ligando, setLigando] = useState(false)
  const [comLuz, setComLuz] = useState(false)
  const reduzido = useMovimentoReduzido()
  const [x, y, vezes] = foco ? LUGARES[foco].zoom : [50, 50, 1]
  const chaves = acesas.map(chaveDe).join(' ')
  const meia = [apontado, foco].filter(t => t && !acesas.some(a => a.tipo === t))
  const novas = quieto ? [] : acesas.map(chaveDe).filter(c => !jaAcenderam.has(c))

  useEffect(() => {
    if (!quieto) jaAcenderam = new Set(chaves.split(' '))
  }, [chaves, quieto])

  useLayoutEffect(() => {
    if (!partida || !ligado || jaLigou === chaves) return
    jaLigou = chaves
    setLigando(true)
    setTimeout(() => setLigando(false), 3200)
  }, [partida, ligado, chaves])

  // As ondas entram depois que o PC termina de ligar, para não disputar com a partida nem com a carga da página
  const respirando = vivo && ligado && !ligando && !reduzido
  useEffect(() => {
    if (!respirando) return setComLuz(false)
    const relogio = setTimeout(() => setComLuz(true), 1200)
    return () => clearTimeout(relogio)
  }, [respirando])

  if (falhou) return <p className="palco-recado">A foto do PC não carregou. A escolha das peças funciona normalmente.</p>
  return (
    <div className={`pc ${ligado ? 'ligado' : ''} ${ligando ? 'ligando' : ''} ${so ? 'so-uma' : ''}`} role="img"
      aria-label={ligado ? 'PC montado, aberto e ligado' : 'PC montado e aberto, com as partes que já foram escolhidas acesas'}
      style={{ transform: `scale(${vezes}) translate(${50 - x}%, ${50 - y}%)` }}>
      <img {...DESLIGADO} sizes={tamanhos} alt="" className="pc-foto" onError={() => setFalhou(true)} />
      {meia.map(tipo => <img key={tipo} {...LIGADO} sizes={tamanhos} alt="" className="pc-foto pc-parte meia" style={{ maskImage: MASCARAS[tipo] }} />)}
      {acesas.map(a => <Parte key={chaveDe(a)} tipo={a.tipo} vez={novas.indexOf(chaveDe(a))} mostrada={a.tipo === so} tamanhos={tamanhos} />)}
      <img {...LIGADO} sizes={tamanhos} alt="" className="pc-foto pc-tudo" onLoad={onPronto} />
      {comLuz && <Ondas />}
      {conflito.length > 0 && (
        <svg className="pc-conflito" viewBox="0 0 100 100" aria-hidden="true">
          {conflito.flatMap(tipo => LUGARES[tipo].areas.map(a => <polygon key={tipo + a} points={a} />))}
        </svg>
      )}
      {onAbrir && (
        <svg className="pc-areas" viewBox="0 0 100 100" aria-hidden="true">
          {CAMADAS.map(t => (
            <g key={t.id} onClick={() => onAbrir(t.id)} onPointerEnter={() => onApontar?.(t.id)} onPointerLeave={() => onApontar?.(null)}>
              <title>{t.nome}</title>
              {(LUGARES[t.id].contorno ?? LUGARES[t.id].areas).map(a => <polygon key={a} points={a} />)}
            </g>
          ))}
        </svg>
      )}
    </div>
  )
}

// vez: a posição entre as peças que acabaram de entrar; -1 é peça que já estava acesa
function Parte({ tipo, vez, mostrada, tamanhos }) {
  const [entrada] = useState(vez)
  const [espera] = useState(faltaPousar)
  return (
    <img {...LIGADO} sizes={tamanhos} alt="" className={`pc-foto pc-parte ${entrada >= 0 ? 'nova' : ''} ${mostrada ? 'mostrada' : ''}`}
      style={{ maskImage: MASCARAS[tipo], '--vez': Math.max(entrada, 0), '--espera': `${Math.round(espera)}ms`, '--ordem': ORDEM_DE_LIGAR.indexOf(tipo) }} />
  )
}
