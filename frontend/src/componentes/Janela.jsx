import { useEffect, useRef } from 'react'

// Janela por cima da página. Esc fecha; clicar fora também, a não ser que tenha formulário.
export default function Janela({ titulo, tituloId = 'janela-titulo', classe = '', comFormulario = false, onFechar, children }) {
  const ref = useRef(null)
  useEffect(() => {
    const janela = ref.current
    janela.showModal()
    return () => janela.close()
  }, [])

  return (
    <dialog ref={ref} className={`janela ${classe}`} aria-labelledby={tituloId}
      onCancel={e => { e.preventDefault(); onFechar() }}
      onClick={e => !comFormulario && e.target === ref.current && onFechar()}>
      <div className="janela-dentro">
        {titulo && <h2 id={tituloId}>{titulo}</h2>}
        {children}
      </div>
    </dialog>
  )
}
