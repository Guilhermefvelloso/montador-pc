import { useCallback, useEffect, useState } from 'react'
import { TIPOS } from '../tipos'

const inteiro = (texto, minimo, maximo) => {
  const n = Number(texto)
  return texto && Number.isInteger(n) && n >= minimo && n <= maximo ? n : null
}

function lerDoLink() {
  const params = new URLSearchParams(window.location.search)
  const selecao = {}
  for (const { campo } of TIPOS) {
    if (params.get(campo)) selecao[campo] = params.get(campo)
  }
  selecao.kits = inteiro(params.get('kits'), 1, 4) ?? 1
  return { selecao, salvaId: inteiro(params.get('salva'), 1, Number.MAX_SAFE_INTEGER) }
}

export function paraQuery(selecao) {
  const params = new URLSearchParams()
  for (const { campo } of TIPOS) {
    if (selecao[campo]) params.set(campo, selecao[campo])
  }
  if (selecao.memoria && selecao.kits > 1) params.set('kits', selecao.kits)
  return params.toString()
}

// A montagem mora no endereço da página: recarregar ou mandar o link mantém tudo.
// "salva" é o número dela em "Minhas montagens"; só vale para a dona e fica fora do link copiado.
export function useSelecao() {
  const [{ selecao, salvaId }, setEstado] = useState(lerDoLink)
  const query = paraQuery(selecao)

  useEffect(() => {
    const endereco = [query, salvaId && `salva=${salvaId}`].filter(Boolean).join('&')
    window.history.replaceState(null, '', endereco ? `?${endereco}` : window.location.pathname)
  }, [query, salvaId])

  const mudar = useCallback(novo => setEstado(e => ({ ...e, selecao: { ...e.selecao, ...novo } })), [])
  const escolher = useCallback((campo, codigo) => {
    mudar({ [campo]: codigo, ...(campo === 'memoria' && !codigo && { kits: 1 }) })
  }, [mudar])
  const mudarKits = useCallback(kits => mudar({ kits }), [mudar])
  const limpar = useCallback(() => setEstado({ selecao: { kits: 1 }, salvaId: null }), [])
  const abrir = useCallback((nova, id) => setEstado({ selecao: nova, salvaId: id }), [])
  const marcarSalva = useCallback(id => setEstado(e => ({ ...e, salvaId: id })), [])

  return { selecao, query, salvaId, escolher, mudarKits, limpar, abrir, marcarSalva }
}
