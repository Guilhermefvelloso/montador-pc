import { useLayoutEffect, useRef } from 'react'
import { movimentoReduzido } from './aparencia'

const DURACAO = 450

// Um número que anda até o valor novo. Escreve direto no texto, sem redesenhar a tela a cada quadro.
export default function Contado({ valor, formato }) {
  const texto = useRef(null)
  const mostrado = useRef(valor)
  useLayoutEffect(() => {
    const de = mostrado.current
    const escrever = v => {
      mostrado.current = v
      texto.current.textContent = formato(v)
    }
    if (de === valor || movimentoReduzido()) return escrever(valor)
    const inicio = performance.now()
    let quadro
    const andar = agora => {
      const parte = Math.min(1, Math.max(0, agora - inicio) / DURACAO)
      escrever(parte === 1 ? valor : Math.round(de + (valor - de) * (1 - (1 - parte) ** 3)))
      if (parte < 1) quadro = requestAnimationFrame(andar)
    }
    escrever(de)
    quadro = requestAnimationFrame(andar)
    return () => cancelAnimationFrame(quadro)
  }, [valor, formato])
  return <span ref={texto}>{formato(valor)}</span>
}
