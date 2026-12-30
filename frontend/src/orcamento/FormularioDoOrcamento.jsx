import { useLayoutEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router'
import Campo from '../componentes/Campo'
import { enderecoDoOrcamento, milhar, ORCAMENTO_MAXIMO, USOS, usoPorSlug } from './usos'

const soDigitos = texto => texto.replace(/\D/g, '')

// Quanto gastar e para quê. O valor é o maior texto do formulário, e dá para escrever direto nele.
export default function FormularioDoOrcamento({ orcamento = '5000', uso = USOS[0], onUso }) {
  const navigate = useNavigate()
  const [valor, setValor] = useState(orcamento)
  const [erro, setErro] = useState(null)
  const campo = useRef(null)
  const depoisDoCursor = useRef(0)

  function digitar(e) {
    const { value, selectionStart } = e.target
    depoisDoCursor.current = soDigitos(value.slice(selectionStart)).length
    setValor(soDigitos(value).replace(/^0+/, '').slice(0, 6))
    setErro(null)
  }

  // Os pontos de milhar entram sozinhos, e o cursor continua no algarismo em que estava
  useLayoutEffect(() => {
    const { current } = campo
    if (document.activeElement !== current) return
    let posicao = current.value.length
    for (let faltam = depoisDoCursor.current; faltam > 0 && posicao > 0; posicao--) {
      if (/\d/.test(current.value[posicao - 1])) faltam--
    }
    current.setSelectionRange(posicao, posicao)
  }, [valor])

  function pedir(e) {
    e.preventDefault()
    const problema = !valor ? 'Diga quanto você quer gastar.'
      : Number(valor) > ORCAMENTO_MAXIMO ? `O orçamento pode ir até R$ ${milhar(ORCAMENTO_MAXIMO)}.` : null
    if (problema) {
      setErro(problema)
      campo.current.focus()
      return
    }
    const escolhido = usoPorSlug(new FormData(e.currentTarget).get('uso'))
    navigate(enderecoDoOrcamento(valor, escolhido), { state: { mostrar: true } })
  }

  return (
    <form className="formulario-orcamento" onSubmit={pedir} noValidate>
      <Campo ref={campo} rotulo="Valor do PC" prefixo="R$" inputMode="numeric" autoComplete="off"
        value={milhar(valor)} onChange={digitar} onFocus={e => e.target.select()} erro={erro} />
      <fieldset className="usos">
        <legend>Para que você vai usar</legend>
        <div>
          {USOS.map(u => (
            <label key={u.id}>
              <input type="radio" name="uso" value={u.slug} defaultChecked={u === uso} onChange={() => onUso?.(u)} />
              <span><strong>{u.nome}</strong><small>{u.exemplo}</small></span>
            </label>
          ))}
        </div>
      </fieldset>
      <button type="submit" className="botao grande">Sugerir montagem</button>
    </form>
  )
}
