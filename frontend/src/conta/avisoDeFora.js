import { nomeNaFrase, tipoPorId } from '../montador/tipos'

// A peça foi salva em uma montagem e depois saiu do catálogo
export function avisoDeFora({ tipo, codigo }) {
  const t = tipoPorId(tipo)
  const artigo = t.artigo[0].toUpperCase() + t.artigo.slice(1)
  return `${artigo} ${nomeNaFrase(t)} desta montagem (${codigo}) ${t.artigo === 'as' ? 'saíram' : 'saiu'} do catálogo.`
}
