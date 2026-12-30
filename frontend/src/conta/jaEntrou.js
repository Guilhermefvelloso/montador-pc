// O React não enxerga o cookie do login. Este sinal só diz se vale esperar a resposta do servidor
// antes de mostrar "Entrar" no topo: publicado, o site dorme e leva uns segundos para responder.
const CHAVE = 'ja-entrou'

export function jaEntrou() {
  try {
    return localStorage.getItem(CHAVE) !== null
  } catch {
    return true // sem armazenamento, espera
  }
}

export function lembrarSeEntrou(conta) {
  try {
    if (conta) localStorage.setItem(CHAVE, 'sim')
    else localStorage.removeItem(CHAVE)
  } catch {
    // sem armazenamento, o topo só espera a resposta
  }
}
