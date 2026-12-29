// Única função do projeto que chama fetch.
export async function buscar(caminho, signal) {
  let res
  try {
    res = await fetch(`/api${caminho}`, { headers: { Accept: 'application/json' }, signal })
  } catch (e) {
    if (e.name === 'AbortError') throw e
    throw new Error('Sem conexão com o servidor. Confira se ele está ligado.')
  }
  const dados = await res.json().catch(() => null)
  if (!res.ok) {
    throw new Error(dados?.detail ?? `O servidor respondeu com erro ${res.status}.`)
  }
  return dados
}
