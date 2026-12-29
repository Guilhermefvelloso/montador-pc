import { useEffect, useState } from 'react'
import { buscar } from '../../api/http'
import { useConta } from '../../conta/conta'

// Nome e avisos da montagem que veio de "Minhas montagens".
// Quem não é a dona, ou não está logado, só vê as peças: a ligação é ignorada.
export function useMontagemSalva(id) {
  const { conta } = useConta()
  const [salva, setSalva] = useState(null)

  useEffect(() => {
    if (!id || !conta) return undefined
    const controller = new AbortController()
    buscar(`/montagens/${id}`, controller.signal).then(setSalva, () => {})
    return () => controller.abort()
  }, [id, conta])

  return [conta && salva?.id === id ? salva : null, setSalva]
}
