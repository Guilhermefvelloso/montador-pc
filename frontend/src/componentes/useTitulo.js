import { useEffect } from 'react'

const SITE = 'Montador de PC'

// O nome da tela na aba do navegador e no histórico
export function useTitulo(titulo) {
  useEffect(() => {
    document.title = titulo ? `${titulo} | ${SITE}` : SITE
  }, [titulo])
}
