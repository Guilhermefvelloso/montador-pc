import { useEffect, useState } from 'react'
import { fotoDe } from '../../componentes/Foto'
import { useNaTela } from '../../componentes/useNaTela'
import { FOLHA, FOTO, LUZES } from '../ondas'

const pct = (parte, todo) => `${(parte / todo) * 100}%`
const recorte = (x, y, w, h) => ({
  backgroundImage: `url(${fotoDe('pc-ondas')})`,
  backgroundSize: `${pct(FOLHA[0], w)} ${pct(FOLHA[1], h)}`,
  backgroundPosition: `${pct(x, FOLHA[0] - w)} ${pct(y, FOLHA[1] - h)}`,
})
const PRONTAS = LUZES.map(([x, y, w, h, ax, ay, bx, by, vez]) => ({
  lugar: { left: pct(x, FOTO), top: pct(y, FOTO), width: pct(w, FOTO), height: pct(h, FOTO) },
  vez,
  cores: [recorte(ax, ay, w, h), recorte(bx, by, w, h)],
}))

const VOLTA = 14000 // ms para uma luz passar pelas três cores
const CASAS = 10 // vezes que cabem em uma volta no gabinete
const RESPIRO = 7000
// A cor muda tão devagar que 20 vezes por segundo já parecem contínuas. Uma animação do navegador
// redesenharia a cada quadro do monitor, e em um de 144 Hz isso custa caro com a página parada.
const PASSO = 50

const MEDIDOS = 90 // quadros olhados antes de decidir
const LENTO = 28 // ms por quadro
let aguenta = true // vale para a visita inteira

// A segunda cor entra por cima da foto, a terceira por cima da segunda, e a terceira sai.
function opacidades(tempo, vez) {
  const terco = (((tempo / VOLTA - vez / CASAS) % 1) + 1) % 1 * 3
  if (terco < 1) return [terco, 0]
  if (terco < 2) return [1, terco - 1]
  return [0, 3 - terco]
}

// O PC ligado respira: cada luz passa por três cores, uma atrás da outra em volta do gabinete.
// Só a opacidade muda. Para fora da tela, e desiste em computador que não acompanha.
export default function Ondas() {
  const [raiz, naTela] = useNaTela()
  const [vivas, setVivas] = useState(aguenta)

  useEffect(() => {
    if (!vivas || !naTela) return undefined
    const quadros = []
    let anterior = 0
    let quadro = requestAnimationFrame(function medir(agora) {
      if (anterior) quadros.push(agora - anterior)
      anterior = agora
      if (quadros.length < MEDIDOS) quadro = requestAnimationFrame(medir)
      else if (quadros.sort((a, b) => a - b)[MEDIDOS / 2] > LENTO) {
        aguenta = false
        setVivas(false)
      }
    })
    return () => cancelAnimationFrame(quadro)
  }, [vivas, naTela])

  useEffect(() => {
    if (!vivas || !naTela) return undefined
    const luzes = [...raiz.current.querySelectorAll('span')]
    const respiro = raiz.current.querySelector('b')
    const mudar = () => {
      if (document.hidden) return
      const agora = performance.now()
      luzes.forEach((luz, i) => opacidades(agora, PRONTAS[i].vez).forEach((o, cor) => { luz.children[cor].style.opacity = o.toFixed(3) }))
      respiro.style.opacity = (0.08 * (1 - Math.cos((agora / RESPIRO) * 2 * Math.PI))).toFixed(3)
    }
    mudar()
    const relogio = setInterval(mudar, PASSO)
    return () => clearInterval(relogio)
  }, [raiz, vivas, naTela])

  return (
    <span ref={raiz} className="pc-ondas">
      {vivas && PRONTAS.map(({ lugar, vez, cores }) => (
        <span key={vez} style={lugar}>{cores.map((c, i) => <i key={i} style={c} />)}</span>
      ))}
      {vivas && <b />}
    </span>
  )
}
