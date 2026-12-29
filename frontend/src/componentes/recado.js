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

export function assinar(avisarTela) {
  ouvintes.add(avisarTela)
  return () => ouvintes.delete(avisarTela)
}

// Some sozinho; com ação, fica mais tempo para dar para clicar
export function avisar(texto, rotulo, acao) {
  clearTimeout(relogio)
  proximo += 1
  mostrar({ id: proximo, texto, rotulo, acao })
  relogio = setTimeout(fecharRecado, acao ? 10000 : 6000)
}
