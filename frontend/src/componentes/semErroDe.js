// Quem mexe no campo já está corrigindo: o erro dele sai na hora, e os outros continuam.
export function semErroDe(erro, campo) {
  // mudar a senha também muda a comparação com a repetida
  const saem = campo === 'senha' ? ['senha', 'repetida'] : [campo]
  if (!erro?.campos || !saem.some(nome => nome in erro.campos)) return erro
  const campos = Object.fromEntries(Object.entries(erro.campos).filter(([nome]) => !saem.includes(nome)))
  return Object.keys(campos).length > 0 ? { message: erro.message, status: erro.status, campos } : null
}
