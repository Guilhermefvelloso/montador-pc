import { useId, useState } from 'react'

// Campo de formulário com rótulo, ajuda e o erro que veio da API.
export default function Campo({ rotulo, ajuda, erro, prefixo, antes, descritoPor, className = '', children, type = 'text', ...props }) {
  const id = useId()
  const [visivel, setVisivel] = useState(false)
  const senha = type === 'password'
  const descricoes = [(erro || ajuda) && `${id}-nota`, descritoPor].filter(Boolean).join(' ')
  return (
    <div className={`campo ${className} ${erro ? 'com-erro' : ''}`}>
      <label htmlFor={id}>{rotulo}</label>
      <div className="campo-caixa">
        {antes}
        {prefixo && <span className="campo-prefixo" aria-hidden="true">{prefixo}</span>}
        <input id={id} type={senha && visivel ? 'text' : type} aria-invalid={Boolean(erro)}
          aria-describedby={descricoes || undefined} {...props} />
        {senha && (
          <button type="button" aria-pressed={visivel} aria-label="Mostrar a senha" onClick={() => setVisivel(v => !v)}>
            {visivel ? 'Esconder' : 'Mostrar'}
          </button>
        )}
      </div>
      {(erro || ajuda) && <p id={`${id}-nota`} className="campo-nota">{erro ?? ajuda}</p>}
      {children}
    </div>
  )
}
