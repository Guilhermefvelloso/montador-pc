import { useCallback, useEffect, useState } from 'react'
import { TIPOS } from '../tipos'

function lerDoLink() {
  const params = new URLSearchParams(window.location.search)
  const selecao = {}
  for (const { campo } of TIPOS) {
    if (params.get(campo)) selecao[campo] = params.get(campo)
  }
  const kits = Number(params.get('kits'))
  selecao.kits = Number.isInteger(kits) && kits >= 1 && kits <= 4 ? kits : 1
  return selecao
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
export function useSelecao() {
  const [selecao, setSelecao] = useState(lerDoLink)
  const query = paraQuery(selecao)

  useEffect(() => {
    window.history.replaceState(null, '', query ? `?${query}` : window.location.pathname)
  }, [query])

  const escolher = useCallback((campo, codigo) => {
    setSelecao(s => ({ ...s, [campo]: codigo, ...(campo === 'memoria' && !codigo && { kits: 1 }) }))
  }, [])
  const mudarKits = useCallback(kits => setSelecao(s => ({ ...s, kits })), [])
  const limpar = useCallback(() => setSelecao({ kits: 1 }), [])

  return { selecao, query, escolher, mudarKits, limpar }
}
