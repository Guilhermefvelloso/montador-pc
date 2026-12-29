import { useOutletContext } from 'react-router'

// O que o Montador entrega para as telas dele: a montagem conferida, a seleção e o que dá para fazer com ela.
export const useMontador = () => useOutletContext()
