import { movimentoReduzido } from '../componentes/aparencia'
import { LUGARES } from './lugares'

const DURACAO = 440
let pousaEm = 0

// Quanto falta para a peça chegar no PC: a luz dela espera por isso para acender
export const faltaPousar = () => Math.max(0, pousaEm - performance.now())

// A foto escolhida vai da lista até o lugar dela no PC ao lado. É uma cópia por cima da tela:
// não recebe clique, não empurra nada e some quando chega.
export function voar(foto, tipo) {
  const pc = document.querySelector('.lateral-foto .pc')
  if (!foto || !pc || movimentoReduzido()) return
  const de = foto.getBoundingClientRect()
  const janela = pc.parentElement.getBoundingClientRect()
  if (janela.bottom < 80 || janela.top > innerHeight) return // no celular, o PC pode ter ficado lá em cima
  const inteiro = pc.getBoundingClientRect()
  const [x, y] = LUGARES[tipo].zoom
  const dx = inteiro.left + (inteiro.width * x) / 100 - (de.left + de.width / 2)
  const dy = inteiro.top + (inteiro.height * y) / 100 - (de.top + de.height / 2)
  const tamanho = Math.min(1.5, (janela.width * 0.5) / de.width)

  const copia = foto.cloneNode()
  copia.classList.add('voando')
  Object.assign(copia.style, { left: `${de.left}px`, top: `${de.top}px`, width: `${de.width}px`, height: `${de.height}px` })
  document.body.append(copia)
  pousaEm = performance.now() + DURACAO * 0.8
  copia.animate([
    { transform: 'none', opacity: 1 },
    { transform: `translate(${dx * 0.5}px, ${dy * 0.5 - 28}px) scale(${(1 + tamanho) / 2 + 0.06})`, opacity: 1, offset: 0.5 },
    { transform: `translate(${dx}px, ${dy}px) scale(${tamanho})`, opacity: 0 },
  ], { duration: DURACAO, easing: 'cubic-bezier(.35, 0, .25, 1)' }).finished.finally(() => copia.remove())
}
