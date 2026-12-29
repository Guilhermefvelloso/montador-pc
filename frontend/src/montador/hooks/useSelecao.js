import { useCallback, useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router'
import { TIPOS } from '../tipos'
import { lembrarMontagem } from '../ultimaMontagem'

const inteiro = (texto, minimo, maximo) => {
  const n = Number(texto)
  return texto && Number.isInteger(n) && n >= minimo && n <= maximo ? n : null
}

function lerDoEndereco(busca) {
  const params = new URLSearchParams(busca)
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

// Do que a API devolve para a seleção: serve para abrir uma montagem salva ou pronta
export function selecaoDe(montagem) {
  const selecao = { kits: montagem.kitsDeMemoria }
  for (const { id, campo } of TIPOS) selecao[campo] = montagem.pecas.find(p => p.tipo === id)?.codigo
  return selecao
}

export function enderecoDe(selecao, salvaId) {
  const partes = [paraQuery(selecao), salvaId && `salva=${salvaId}`].filter(Boolean)
  return partes.length ? `?${partes.join('&')}` : ''
}

// A montagem mora no endereço da página: recarregar ou mandar o link mantém tudo.
// "salva" é o número dela em "Minhas montagens"; só vale para a dona e fica fora do link copiado.
export function useSelecao() {
  const { pathname, search } = useLocation()
  const navigate = useNavigate()
  const [{ selecao, salvaId }, setEstado] = useState(() => lerDoEndereco(search))
  const endereco = enderecoDe(selecao, salvaId)

  // Vale o que a pessoa escolheu por último, mesmo ao usar o "voltar" do navegador entre as telas
  useEffect(() => {
    if (search !== endereco) navigate({ pathname, search: endereco }, { replace: true, preventScrollReset: true })
    lembrarMontagem(endereco)
  }, [pathname, search, endereco, navigate])

  const mudar = useCallback(novo => setEstado(e => ({ ...e, selecao: { ...e.selecao, ...novo } })), [])
  const escolher = useCallback((campo, codigo) => {
    mudar({ [campo]: codigo, ...(campo === 'memoria' && !codigo && { kits: 1 }) })
  }, [mudar])
  const mudarKits = useCallback(kits => mudar({ kits }), [mudar])
  const abrir = useCallback((nova, id = null) => setEstado({ selecao: nova, salvaId: id }), [])
  const marcarSalva = useCallback(id => setEstado(e => ({ ...e, salvaId: id })), [])

  return { selecao, query: paraQuery(selecao), endereco, salvaId, escolher, mudarKits, abrir, marcarSalva }
}
