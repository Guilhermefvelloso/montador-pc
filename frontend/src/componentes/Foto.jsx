import { useState } from 'react'
import creditos from '../fotos/creditos.json'
import Miniatura from './Miniatura'

const porCodigo = arquivos => Object.fromEntries(
  Object.entries(arquivos).map(([caminho, url]) => [caminho.split('/').pop().replace(/\.\w+$/, ''), url]),
)

// Do Wikimedia Commons, já recortadas. A licença pede crédito, que está em creditos.json.
const DO_COMMONS = porCodigo(import.meta.glob('../fotos/*.webp', { eager: true, import: 'default' }))

// Suas, com o código da peça no nome. Ganham das outras e não levam crédito.
const MINHAS = porCodigo({
  ...import.meta.glob('../fotos/*.{jpg,jpeg,png,avif}', { eager: true, import: 'default' }),
  ...import.meta.glob('../fotos/minhas/*.{jpg,jpeg,png,webp,avif}', { eager: true, import: 'default' }),
})

export const fotoDe = nome => MINHAS[nome] ?? DO_COMMONS[nome]
export const creditoDe = nome => (MINHAS[nome] ? undefined : creditos[nome])

// Tenta na ordem: a foto, a imagem do modelo 3D e, por fim, o ícone do tipo.
export default function Foto({ peca, tipo = peca.tipo, prioridade = false }) {
  const [falhas, setFalhas] = useState(0)
  const foto = fotoDe(peca.codigo)
  const opcoes = [
    foto && { src: foto, classe: MINHAS[peca.codigo] ? 'minha' : '' },
    { src: `/pecas/${peca.codigo}.webp`, classe: tipo === 'PROCESSADOR' ? 'modelo pequena' : 'modelo' },
  ].filter(Boolean)

  const atual = opcoes[falhas]
  if (!atual) return <span className="foto sem-foto"><Miniatura tipo={tipo} /></span>
  return (
    <img key={atual.src} className={`foto ${atual.classe}`} src={atual.src} alt="" width="1200" height="900"
      loading={prioridade ? 'eager' : 'lazy'} decoding="async" onError={() => setFalhas(f => f + 1)} />
  )
}
