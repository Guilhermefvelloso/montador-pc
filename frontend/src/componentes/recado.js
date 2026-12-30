const RECENTE = 700 // ms

let recado = null
let relogio
let proximo = 0
const ouvintes = new Set()

function mostrar(novo) {
  recado = novo
  ouvintes.forEach(avisarTela => avisarTela())
}

export const recadoAtual = () => recado
export const fecharRecado = () => mostrar(null)

// Trocou de tela: o recado era da outra. O que acabou de sair fica, porque veio junto com a troca
export function fecharAntigo() {
  if (recado && performance.now() - recado.em > RECENTE) fecharRecado()
}

export function assinar(avisarTela) {
  ouvintes.add(avisarTela)
  return () => ouvintes.delete(avisarTela)
}

// Some sozinho; com ação, fica mais tempo para dar para clicar
export function avisar(texto, rotulo, acao) {
  clearTimeout(relogio)
  proximo += 1
  mostrar({ id: proximo, texto, rotulo, acao, em: performance.now() })
  relogio = setTimeout(fecharRecado, acao ? 10000 : 6000)
}
