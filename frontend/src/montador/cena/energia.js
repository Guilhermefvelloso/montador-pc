import { createContext } from 'react'

// true quando o PC está ligado: as ventoinhas giram
export const Energia = createContext(false)

// true no modo leve: as peças aparecem direto no lugar, sem animação
export const Leve = createContext(false)
