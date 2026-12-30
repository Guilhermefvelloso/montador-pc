import { useCallback, useState } from 'react'

// Sem placa de vídeo o navegador desenha o 3D no processador, e tudo trava.
function semPlacaDeVideo() {
  try {
    const gl = document.createElement('canvas').getContext('webgl2')
    const info = gl?.getExtension('WEBGL_debug_renderer_info')
    const nome = info ? gl.getParameter(info.UNMASKED_RENDERER_WEBGL) : ''
    gl?.getExtension('WEBGL_lose_context')?.loseContext()
    return /basic render|swiftshader|llvmpipe|software/i.test(nome)
  } catch {
    return false
  }
}
const SEM_PLACA = semPlacaDeVideo()

// Dois degraus para o computador que não acompanha. Leve: sem sombras nem brilho, mas as ventoinhas giram.
// Quieto: também sem ventoinhas, e só redesenha quando algo muda. Sem placa de vídeo já começa quieto.
export function useModoLeve() {
  const [nivel, setNivel] = useState(SEM_PLACA ? 2 : 0)
  const aliviar = useCallback(() => setNivel(n => Math.min(2, n + 1)), [])
  return { leve: nivel > 0, quieto: nivel > 1, nivel, aliviar }
}
