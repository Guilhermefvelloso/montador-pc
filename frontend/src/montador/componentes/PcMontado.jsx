import { useState } from 'react'
import { fotoDe } from '../../componentes/Foto'
import { LUGARES } from '../lugares'
import { estaLigado, pecaDe, tipoPorId, TIPOS, ventoinhasDoGabinete } from '../tipos'

const FOTO = fotoDe('pc-montado')

// De baixo para cima: o que fica por cima recebe o clique
const CAMADAS = ['GABINETE', 'PLACA_MAE', 'FONTE', 'ARMAZENAMENTO', 'PLACA_DE_VIDEO', 'VENTOINHA', 'PROCESSADOR', 'MEMORIA'].map(tipoPorId)

// Foto real de um PC aberto. Ela começa apagada, e cada parte acende quando a peça é escolhida.
// foco: a parte que a vitrine mostra de perto. apontado: a parte da chamada sob o mouse.
export default function PcMontado({ montagem, foco, apontado, onApontar, onAbrir }) {
  const [falhou, setFalhou] = useState(false)
  const ligado = estaLigado(montagem)
  const [x, y, vezes] = foco ? LUGARES[foco].zoom : [50, 50, 1]

  function luz(tipo) {
    if (pecaDe(montagem, tipo)) return 'acesa'
    if (tipo === 'VENTOINHA' && ventoinhasDoGabinete(montagem) > 0) return 'acesa'
    return tipo === apontado || tipo === foco ? 'meia' : ''
  }

  if (falhou) return <p className="palco-recado">A foto do PC não carregou. A escolha das peças funciona normalmente.</p>
  return (
    <svg className="pc-foto" viewBox="0 0 100 100" role="img"
      aria-label="PC montado e aberto, com as partes que você já escolheu acesas"
      style={{ transform: `scale(${vezes}) translate(${50 - x}%, ${50 - y}%)` }}>
      <defs>
        <filter id="pc-borrar" x="-10%" y="-10%" width="120%" height="120%"><feGaussianBlur stdDeviation="0.9" /></filter>
        <mask id="pc-acesas" maskUnits="userSpaceOnUse" x="0" y="0" width="100" height="100">
          <g fill="#fff" filter="url(#pc-borrar)">
            {TIPOS.map(t => LUGARES[t.id].areas.map(a => <polygon key={a} points={a} className={`pc-luz ${luz(t.id)}`} />))}
          </g>
          <rect width="100" height="100" fill="#fff" className={`pc-luz tudo ${ligado ? 'acesa' : ''}`} />
        </mask>
      </defs>
      <image href={FOTO} width="100" height="100" className="pc-apagado" onError={() => setFalhou(true)} />
      <image href={FOTO} width="100" height="100" mask="url(#pc-acesas)" />
      {onAbrir && CAMADAS.map(t => (
        <g key={t.id} className="pc-area" onClick={() => onAbrir(t.id)}
          onPointerEnter={() => onApontar?.(t.id)} onPointerLeave={() => onApontar?.(null)}>
          <title>{t.nome}</title>
          {(LUGARES[t.id].contorno ?? LUGARES[t.id].areas).map(a => <polygon key={a} points={a} />)}
        </g>
      ))}
    </svg>
  )
}
