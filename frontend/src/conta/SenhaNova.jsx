import { useId, useState } from 'react'
import Campo from '../componentes/Campo'
import { ehPessoal, forcaDa, MINIMO, tamanho } from './forca'

// Os dois campos da senha nova, com o que ela precisa ter marcado enquanto a pessoa digita.
export default function SenhaNova({ rotulo = 'Senha', nome, email, erros = {}, autoFocus }) {
  const id = useId()
  const [senha, setSenha] = useState('')
  const [repetida, setRepetida] = useState('')
  const faltam = MINIMO - tamanho(senha)
  const iguais = repetida !== '' && repetida === senha
  const forca = forcaDa(senha, nome, email)

  return (
    <>
      <Campo rotulo={rotulo} name="senha" type="password" autoComplete="new-password" erro={erros.senha}
        descritoPor={id} autoFocus={autoFocus} value={senha} onChange={e => setSenha(e.target.value)}>
        <div id={id} className="senha-exigencias">
          <ul>
            <Exigencia feita={faltam <= 0}>
              {MINIMO} caracteres ou mais{senha && faltam > 0 && <>, {faltam === 1 ? 'falta 1' : `faltam ${faltam}`}</>}
            </Exigencia>
            <Exigencia feita={senha !== '' && !ehPessoal(senha, nome, email)}>Diferente do seu nome e do seu e-mail</Exigencia>
          </ul>
          <div className={`senha-forca nivel-${senha ? forca.nivel : 0}`}>
            <i aria-hidden="true"><b /><b /><b /><b /></i>
            <span>{senha ? <>Força estimada: <strong>{forca.nome}</strong></> : 'Uma frase com algumas palavras já serve.'}</span>
          </div>
        </div>
      </Campo>
      <Campo rotulo="Repita a senha" name="repetida" type="password" autoComplete="new-password" erro={erros.repetida}
        value={repetida} onChange={e => setRepetida(e.target.value)}
        ajuda={iguais ? <span className="senha-iguais"><Marcado />As duas são iguais</span> : undefined} />
    </>
  )
}

function Exigencia({ feita, children }) {
  return (
    <li className={feita ? 'feita' : ''}>
      <Marcado />
      <span>{children}{feita && <span className="so-leitor">, feito</span>}</span>
    </li>
  )
}

const Marcado = () => (
  <svg className="marcado" viewBox="0 0 18 18" aria-hidden="true"><circle cx="9" cy="9" r="8" /><path d="M5 9.4l2.7 2.7L13 6.6" /></svg>
)
