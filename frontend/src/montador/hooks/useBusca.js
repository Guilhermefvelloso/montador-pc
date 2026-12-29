import { useEffect, useState } from 'react'
import { buscar } from '../../api/http'

// Busca na API e mantém o resultado anterior na tela enquanto o novo não chega.
export function useBusca(caminho) {
  const [estado, setEstado] = useState({ caminho: null, dados: null, erro: null })
  const [tentativa, setTentativa] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    buscar(caminho, controller.signal)
      .then(dados => setEstado({ caminho, dados, erro: null }))
      .catch(e => {
        if (e.name !== 'AbortError') setEstado({ caminho, dados: null, erro: e.message })
      })
    return () => controller.abort()
  }, [caminho, tentativa])

  return {
    dados: estado.dados,
    erro: estado.erro,
    atualizando: estado.caminho !== caminho,
    tentarDeNovo: () => setTentativa(t => t + 1),
  }
}
