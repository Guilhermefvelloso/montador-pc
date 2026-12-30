import { useEffect, useRef, useState } from 'react'

// Diz se o elemento está à vista, para parar o que se mexe fora da tela.
// umaVez: depois que apareceu, continua valendo. É para o que acontece uma vez só, quando a pessoa chega nele.
export function useNaTela({ umaVez = false, quanto = 0 } = {}) {
  const elemento = useRef(null)
  const [visto, setVisto] = useState(false)
  useEffect(() => {
    const olho = new IntersectionObserver(([{ isIntersecting }]) => {
      setVisto(isIntersecting)
      if (isIntersecting && umaVez) olho.disconnect()
    }, { threshold: quanto })
    olho.observe(elemento.current)
    return () => olho.disconnect()
  }, [umaVez, quanto])
  return [elemento, visto]
}
