import { useLayoutEffect, useRef, useState } from 'react'
import { LUGARES, posicaoDaChamada } from '../lugares'
import { TIPOS } from '../tipos'

// As linhas do manual: ligam cada chamada ao lugar da peça na foto. Aparecem enquanto a
// peça falta e, depois de escolhida, só com o mouse ou o foco na chamada.
export default function Linhas({ visivel, destaque }) {
  const ref = useRef(null)
  const [palco, setPalco] = useState(null)

  useLayoutEffect(() => {
    const medir = new ResizeObserver(([{ contentRect: { width, height } }]) => setPalco({ width, height }))
    medir.observe(ref.current.parentElement)
    return () => medir.disconnect()
  }, [])

  return (
    <svg ref={ref} className="linhas" aria-hidden="true">
      {palco && TIPOS.map(t => (
        <Linha key={t.id} tipo={t.id} palco={palco} visivel={visivel(t.id)} destaque={destaque === t.id} />
      ))}
    </svg>
  )
}

function Linha({ tipo, palco: { width, height }, visivel, destaque }) {
  const { lado, linha } = posicaoDaChamada(tipo)
  const foto = Math.min(width, height)
  const [ax, ay] = LUGARES[tipo].ancora
  const x = Math.min(width - 16, (width - foto) / 2 + (ax / 100) * foto)
  const y = (height - foto) / 2 + (ay / 100) * foto
  const borda = lado === 'esquerda' ? 0 : width
  const altura = ((linha + 0.5) / 4) * height
  // reta até a dobra e, dela, em diagonal até a peça
  const dobra = lado === 'esquerda' ? Math.max(0, x - Math.abs(y - altura)) : Math.min(width, x + Math.abs(y - altura))
  return (
    <g className={`linha ${visivel ? 'visivel' : ''} ${destaque ? 'destaque' : ''}`}>
      <path d={`M${borda} ${altura}H${dobra}L${x} ${y}`} />
      <circle cx={x} cy={y} r="4.5" />
      <path className="linha-mais" d={`M${x - 5} ${y}h10M${x} ${y - 5}v10`} />
    </g>
  )
}
