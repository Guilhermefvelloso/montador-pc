// Uma estimativa de quanto a senha resiste a quem tenta adivinhar. Conta palavras e pedaços, não
// caracteres: "Senha@12345678" tem de tudo e mesmo assim é das primeiras tentativas.
const COMUNS = ['senha', 'password', 'admin', 'brasil', 'mudar', 'teste', 'amor', 'jesus', 'deus', 'flamengo',
  'corinthians', 'palmeiras', 'vasco', 'santos', 'gremio', 'futebol', 'familia', 'qwerty', 'asdf', 'login',
  'usuario', 'montador', 'computador', 'princesa', 'iloveyou', 'welcome', 'dragon', 'master', 'abc']
const FILAS = ['abcdefghijklmnopqrstuvwxyz', '01234567890', 'qwertyuiop', 'asdfghjkl', 'zxcvbnm']

export const MINIMO = 12
export const tamanho = senha => [...senha].length

const NIVEIS = [
  [30, 'fraca'],
  [45, 'razoável'],
  [60, 'boa'],
  [Infinity, 'forte'],
]

const vizinhas = (a, b) => a === b || FILAS.some(f => f.includes(a + b) || f.includes(b + a))

// Em "aaaa" ou "1234" só o começo é escolha; o resto se adivinha sozinho
function escolhas(texto) {
  let conta = 0
  for (let i = 0; i < texto.length; i++) conta += i && vizinhas(texto[i - 1], texto[i]) ? .25 : 1
  return conta
}

function pedaco(texto) {
  if (/^(19|20)\d\d$/.test(texto)) return 6
  if (/^\d+$/.test(texto)) return escolhas(texto) * 3.3
  if (/^\p{L}+$/u.test(texto)) {
    if (COMUNS.includes(texto)) return 4
    const n = escolhas(texto)
    return Math.min(n * 4.7, 6 + n * 1.5) // uma palavra vale bem menos do que letras sorteadas
  }
  return escolhas(texto) * 4
}

const palavras = texto => (texto ?? '').toLowerCase().split(/[^\p{L}\d]+/u).filter(p => p.length > 2)

export function forcaDa(senha, nome, email) {
  if (tamanho(senha) < MINIMO) return { nivel: 0, nome: 'curta demais' }
  const pessoais = [...palavras(nome), ...palavras(email?.split('@')[0])]
  const pedacos = senha.match(/\p{Lu}?\p{Ll}+|\p{Lu}+|\d+|[^\p{L}\d]+/gu) ?? [senha]
  const vistos = new Set()
  let bits = 0
  for (const original of pedacos) {
    const p = original.toLowerCase()
    bits += vistos.has(p) || pessoais.includes(p) ? 1 : pedaco(p)
    vistos.add(p)
  }
  const nivel = NIVEIS.findIndex(([ate]) => bits < ate)
  return { nivel: nivel + 1, nome: NIVEIS[nivel][1] }
}

// A mesma regra do servidor, em ExameDaSenha.java
export function ehPessoal(senha, nome = '', email = '') {
  const s = senha.trim().toLowerCase()
  return [nome.trim(), nome.replace(/\s/g, ''), email.trim(), email.trim().split('@')[0]]
    .some(texto => texto && texto.toLowerCase() === s)
}
