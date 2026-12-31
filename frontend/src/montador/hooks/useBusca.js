import { useEffect, useState } from 'react'
import { buscar } from '../../api/http'

// Catálogo e montagem são iguais para todo mundo e só mudam em uma publicação nova:
// o que já chegou serve até a página recarregar, e dá para pedir antes de a pessoa precisar.
const PODE_GUARDAR = /^\/(montagem|pecas)\b/
const guardadas = new Map()

function guardar(caminho, dados) {
  if (PODE_GUARDAR.test(caminho)) guardadas.set(caminho, dados)
  return dados
}

// Se falhar, tudo bem: a tela pede de novo quando precisar.
export async function adiantar(caminho) {
  if (guardadas.has(caminho)) return guardadas.get(caminho)
  return buscar(caminho).then(dados => guardar(caminho, dados)).catch(() => null)
}

// Busca na API e mantém o resultado anterior na tela enquanto o novo não chega.
export function useBusca(caminho) {
  const [estado, setEstado] = useState({ caminho: null, dados: null, erro: null })
  const [tentativa, setTentativa] = useState(0)
  const pronta = guardadas.get(caminho)

  useEffect(() => {
    if (guardadas.has(caminho)) {
      setEstado({ caminho, dados: guardadas.get(caminho), erro: null })
      return undefined
    }
    const controller = new AbortController()
    buscar(caminho, controller.signal)
      .then(dados => setEstado({ caminho, dados: guardar(caminho, dados), erro: null }))
      .catch(e => {
        if (e.name !== 'AbortError') setEstado({ caminho, dados: null, erro: e.message })
      })
    return () => controller.abort()
  }, [caminho, tentativa])

  return {
    dados: pronta ?? estado.dados,
    erro: pronta ? null : estado.erro,
    atualizando: !pronta && estado.caminho !== caminho,
    tentarDeNovo: () => setTentativa(t => t + 1),
  }
}
