import { useEffect, useState } from 'react'

export const CORES = [
  { nome: 'Ciano', valor: '#5cd2ff' },
  { nome: 'Roxo', valor: '#b392ff' },
  { nome: 'Rosa', valor: '#ff86bd' },
  { nome: 'Laranja', valor: '#ff9d5c' },
  { nome: 'Verde', valor: '#6fe3a1' },
  { nome: 'Branco', valor: '#eef1ff' },
]

function salva() {
  try {
    const cor = localStorage.getItem('cor-rgb')
    return CORES.some(c => c.valor === cor) ? cor : CORES[0].valor
  } catch {
    return CORES[0].valor
  }
}

// A cor do RGB do PC também é a cor de destaque do site.
export function useCorRgb() {
  const [cor, setCor] = useState(salva)

  useEffect(() => {
    document.documentElement.style.setProperty('--rgb', cor)
    try {
      localStorage.setItem('cor-rgb', cor)
    } catch {
      // sem armazenamento, a cor só não fica guardada
    }
  }, [cor])

  return [cor, setCor]
}
