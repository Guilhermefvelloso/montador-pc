import { LUGARES } from './lugares'
import { estaLigado, pecaDe, ventoinhasDoGabinete } from './tipos'

// O caminho da energia quando um PC liga: da fonte até as ventoinhas
export const ORDEM_DE_LIGAR = ['FONTE', 'PLACA_MAE', 'PROCESSADOR', 'MEMORIA', 'ARMAZENAMENTO', 'PLACA_DE_VIDEO', 'VENTOINHA', 'GABINETE']

// A máscara deixa ver a foto acesa só no lugar da peça, com a borda macia e um pouco de luz em volta.
// O gabinete é o corpo do PC: com ele, o resto aparece de leve.
function mascara(tipo) {
  const formas = LUGARES[tipo].areas.map(a => `<polygon points="${a}"/>`).join('')
  const filtro = (id, raio) => `<filter id="${id}" filterUnits="userSpaceOnUse" x="-20" y="-20" width="140" height="140"><feGaussianBlur stdDeviation="${raio}"/></filter>`
  const corpo = tipo === 'GABINETE' ? '<rect width="100" height="100" opacity=".2"/>' : ''
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100" width="1000" height="1000">${filtro('b', 0.5)}${filtro('v', 4.5)}`
    + `<g fill="#fff">${corpo}<g filter="url(#v)" opacity=".6">${formas}</g><g filter="url(#b)">${formas}</g></g></svg>`
  return `url("data:image/svg+xml,${encodeURIComponent(svg)}")`
}
export const MASCARAS = Object.fromEntries(Object.keys(LUGARES).map(tipo => [tipo, mascara(tipo)]))

// O que uma montagem acende. A peça vem com o código para a troca também piscar.
export function luzesDe(montagem) {
  const acesas = Object.keys(LUGARES)
    .filter(tipo => pecaDe(montagem, tipo) || (tipo === 'VENTOINHA' && ventoinhasDoGabinete(montagem) > 0))
    .map(tipo => ({ tipo, codigo: pecaDe(montagem, tipo)?.codigo ?? 'do-gabinete' }))
  return { acesas, ligado: estaLigado(montagem) }
}
