// Único arquivo do projeto que chama fetch.

const COOKIE_CSRF = 'MONTADOR_XSRF'
const SEM_RESPOSTA = 'O site não respondeu. Confira a internet e tente de novo em instantes.'

// O erro que a API explicou: mensagem em português, status e, nos formulários, o erro de cada campo.
export class ErroDaApi extends Error {
  constructor(mensagem, status, campos = {}) {
    super(mensagem)
    this.status = status
    this.campos = campos
  }
}

async function chamar(metodo, caminho, { corpo, token, signal } = {}) {
  let res
  try {
    res = await fetch(`/api${caminho}`, {
      method: metodo,
      headers: {
        Accept: 'application/json',
        ...(corpo && { 'Content-Type': 'application/json' }),
        ...(token && { 'X-XSRF-TOKEN': token }),
      },
      body: corpo && JSON.stringify(corpo),
      signal,
    })
  } catch (e) {
    if (e.name === 'AbortError') throw e
    throw new ErroDaApi(SEM_RESPOSTA, 0)
  }
  const dados = await res.json().catch(() => null)
  if (!res.ok) {
    // sem explicação da API, quem respondeu foi o que está na frente dela
    const mensagem = dados?.detail ?? (res.status >= 500 ? SEM_RESPOSTA : `O site respondeu com erro ${res.status}.`)
    throw new ErroDaApi(mensagem, res.status, dados?.campos)
  }
  return dados
}

export const buscar = (caminho, signal) => chamar('GET', caminho, { signal })

const tokenCsrf = () => document.cookie.split('; ').find(c => c.startsWith(`${COOKIE_CSRF}=`))?.split('=')[1]

// Para o que muda alguma coisa no servidor. O token CSRF chega em um cookie e volta no
// cabeçalho; se ele faltar ou vencer, busca outro e tenta mais uma vez.
export async function enviar(metodo, caminho, corpo) {
  if (!tokenCsrf()) await buscar('/sessao')
  try {
    return await chamar(metodo, caminho, { corpo, token: tokenCsrf() })
  } catch (e) {
    if (e.status !== 403) throw e
    await buscar('/sessao')
    return chamar(metodo, caminho, { corpo, token: tokenCsrf() })
  }
}
