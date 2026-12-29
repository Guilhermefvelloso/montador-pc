import { useState } from 'react'
import creditos from '../../fotos/creditos.json'
import Miniatura from './Miniatura'

// Fotos salvas por você em src/fotos, com o código da peça no nome,
// por exemplo src/fotos/gigabyte-rtx-2060.jpg. Elas ganham das do Wikimedia.
const LOCAIS = Object.fromEntries(
  Object.entries(import.meta.glob('../../fotos/*.{jpg,jpeg,png,webp,avif}', { eager: true, import: 'default' }))
    .map(([caminho, url]) => [caminho.split('/').pop().replace(/\.\w+$/, ''), url]),
)

// Crédito só quando a foto que aparece é a do Wikimedia Commons
export const creditoDe = codigo => (LOCAIS[codigo] ? undefined : creditos[codigo])
export const temFotoReal = codigo => Boolean(LOCAIS[codigo] ?? creditos[codigo])

// Tenta na ordem: sua foto, Wikimedia, imagem do modelo 3D e, por fim, o ícone do tipo.
export default function Foto({ tipo, peca, grande = false }) {
  const [falhas, setFalhas] = useState(0)
  if (!peca) return <Miniatura tipo={tipo} />

  const credito = creditos[peca.codigo]
  const opcoes = [
    LOCAIS[peca.codigo] && { src: LOCAIS[peca.codigo], classe: 'real' },
    credito && {
      src: grande ? credito.grande : credito.foto,
      classe: credito.preencher ? 'real preencher' : 'real',
    },
    { src: `/pecas/${peca.codigo}.webp`, classe: 'modelo' },
  ].filter(Boolean)

  const atual = opcoes[falhas]
  if (!atual) return <Miniatura tipo={tipo} />
  return (
    <img key={atual.src} className={`foto ${atual.classe}`} src={atual.src} alt="" loading="lazy" decoding="async"
      onError={() => setFalhas(f => f + 1)} />
  )
}
