// A montagem mora no endereço da página. Aqui fica só a cópia do último endereço, para os
// links "Montador" do resto do site voltarem para ela em vez de começar do zero.
const CHAVE = 'ultima-montagem'
let ultima = ler()

function ler() {
  try {
    return sessionStorage.getItem(CHAVE) ?? ''
  } catch {
    return ''
  }
}

export function lembrarMontagem(endereco) {
  ultima = endereco
  try {
    sessionStorage.setItem(CHAVE, endereco)
  } catch {
    // sem armazenamento, só não sobrevive a recarregar a página
  }
}

export const temMontagemAberta = () => ultima !== ''

// Só as peças, sem o número da montagem salva
export function pecasAbertas() {
  const params = new URLSearchParams(ultima)
  params.delete('salva')
  return params.toString()
}
export const caminhoDoMontador = () => `/montador${ultima}`
