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

// Modo leve: sem sombras, brilho nem ventoinhas girando. Só redesenha quando algo muda.
export function useModoLeve() {
  const [leve, setLeve] = useState(SEM_PLACA)
  const aliviar = useCallback(() => setLeve(true), [])
  return [leve, aliviar]
}
