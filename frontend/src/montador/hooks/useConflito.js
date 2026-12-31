import { useEffect, useMemo, useState } from 'react'
import { culpadas } from '../tipos'

const DURACAO = 1500
const vistos = { bancada: new Set(), lista: new Set() }

// Os tipos das peças que não encaixam entre si, só na hora em que o problema aparece.
// Cada problema se mostra uma vez em cada tela.
export function useConflito(montagem, onde) {
  const novos = useMemo(() => (montagem?.problemas ?? [])
    .filter(p => p.nivel === 'ERRO' && !vistos[onde].has(p.mensagem)), [montagem, onde])
  const [tipos, setTipos] = useState([])

  useEffect(() => {
    if (novos.length === 0) {
      setTipos(antes => (antes.length ? [] : antes))
      return undefined
    }
    setTipos(novos.flatMap(culpadas))
    const relogio = setTimeout(() => {
      novos.forEach(p => vistos[onde].add(p.mensagem))
      setTipos([])
    }, DURACAO)
    return () => clearTimeout(relogio)
  }, [novos, onde])

  return tipos
}
