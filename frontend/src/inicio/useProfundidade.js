import { useEffect, useRef } from 'react'
import { useMovimentoReduzido } from '../componentes/aparencia'

const GRAUS = 1.7
const temMouse = matchMedia('(hover: hover) and (pointer: fine)')

// O PC se inclina um pouco para o lado do mouse. Só trabalha enquanto o mouse anda e até assentar.
export function useProfundidade() {
  const area = useRef(null)
  const fundo = useRef(null)
  const reduzido = useMovimentoReduzido()

  useEffect(() => {
    if (reduzido || !temMouse.matches) return undefined
    const { current: capa } = area
    const { style } = fundo.current
    const onde = { x: 0, y: 0, perto: 0 }
    let alvo = { x: 0, y: 0, perto: 0 }
    let quadro = 0
    let antes = 0

    function assentar(agora) {
      const passo = 1 - Math.exp(-Math.min(agora - antes, 50) / 130) // igual em tela de 60 e de 144 quadros
      antes = agora
      let falta = 0
      for (const k of ['x', 'y', 'perto']) {
        falta = Math.max(falta, Math.abs(alvo[k] - onde[k]))
        onde[k] += (alvo[k] - onde[k]) * passo
      }
      style.transform = `perspective(1100px) scale(${1 + onde.perto * 0.045}) rotateX(${-onde.y * GRAUS}deg) rotateY(${onde.x * GRAUS}deg)`
      quadro = falta > 0.002 ? requestAnimationFrame(assentar) : 0
    }
    function mirar(novo) {
      alvo = novo
      if (quadro) return
      antes = performance.now()
      quadro = requestAnimationFrame(assentar)
    }
    const andou = e => {
      if (e.pointerType !== 'mouse') return
      mirar({ x: (e.clientX / innerWidth) * 2 - 1, y: (e.clientY / innerHeight) * 2 - 1, perto: 1 })
    }
    const saiu = () => mirar({ x: 0, y: 0, perto: 0 })
    capa.addEventListener('pointermove', andou, { passive: true })
    capa.addEventListener('pointerleave', saiu)
    return () => {
      cancelAnimationFrame(quadro)
      capa.removeEventListener('pointermove', andou)
      capa.removeEventListener('pointerleave', saiu)
      style.transform = ''
    }
  }, [reduzido])

  return { area, fundo }
}
