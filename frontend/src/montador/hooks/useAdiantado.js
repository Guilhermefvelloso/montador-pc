import { useEffect } from 'react'
import { fotoDe } from '../../componentes/Foto'
import { emOrdem } from '../tipos'
import { adiantar } from './useBusca'

const FOTOS = 6 // as que aparecem sem rolar

// Enquanto a pessoa olha uma lista, a próxima já vem com as fotos. A montagem vazia também, para o "Recomeçar".
export function useAdiantado(proximo, query) {
  useEffect(() => { adiantar('/montagem?') }, [])

  useEffect(() => {
    if (!proximo || navigator.connection?.saveData) return undefined
    let vale = true
    adiantar(`/montagem/opcoes/${proximo}?${query}`).then(opcoes => {
      if (!vale || !opcoes) return
      // a mesma ordem da lista: quem encaixa primeiro, do mais barato ao mais caro
      const primeiras = emOrdem(opcoes).slice(0, FOTOS)
      for (const { peca } of primeiras) {
        const foto = fotoDe(peca.codigo)
        if (foto) new Image().src = foto
      }
    })
    return () => { vale = false }
  }, [proximo, query])
}
