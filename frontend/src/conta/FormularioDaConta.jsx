import { useRef, useState } from 'react'
import Campo from '../componentes/Campo'
import { semErroDe } from '../componentes/semErroDe'
import { useConta } from './conta'
import SenhaNova from './SenhaNova'

const BOTAO = { entrar: 'Entrar', criar: 'Continuar', esqueci: 'Mandar o código' }

// O mesmo formulário serve para entrar, criar conta e pedir a senha nova. Ao trocar, o que foi digitado vai junto.
export default function FormularioDaConta({ tela, inicial, recado, onMudarTela, onPronto }) {
  const { entrar, pedirConta, esqueciASenha } = useConta()
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)
  const [digitado, setDigitado] = useState(inicial)
  const form = useRef(null)
  const campos = erro?.campos ?? {}
  const criando = tela === 'criar'

  const ler = () => {
    const { nome = digitado.nome, email } = Object.fromEntries(new FormData(form.current))
    return { nome, email: email.trim() }
  }

  function aoDigitar(e) {
    const { name } = e.target
    setErro(atual => semErroDe(atual, name))
    if (criando) setDigitado(ler())
  }

  async function enviar(e) {
    e.preventDefault()
    const { repetida, ...dados } = Object.fromEntries(new FormData(form.current))
    if (criando && dados.senha !== repetida) {
      setErro({ campos: { repetida: 'As duas senhas precisam ser iguais.' } })
      form.current.elements.repetida.focus()
      return
    }
    setEnviando(true)
    setErro(null)
    try {
      const conta = await { entrar, criar: pedirConta, esqueci: esqueciASenha }[tela](dados)
      if (conta) onPronto()
      else onMudarTela('codigo', ler())
    } catch (falha) {
      setErro(falha)
      setEnviando(false)
      const comErro = [...form.current.elements].find(campo => falha.campos?.[campo.name])
      ;(comErro ?? form.current.elements[falha.status === 401 ? 'senha' : 'email']).focus()
    }
  }

  return (
    <form ref={form} className="formulario" onSubmit={enviar} onInput={aoDigitar} noValidate>
      {erro && Object.keys(campos).length === 0 && <p className="faixa erro" role="alert">{erro.message}{tela === 'entrar' && erro.status === 401 && ' Se ainda não tem conta, crie uma abaixo.'}</p>}
      {recado && !erro && <p className="faixa certo" role="status">{recado}</p>}
      {criando && <Campo rotulo="Nome" name="nome" autoComplete="name" maxLength={80} defaultValue={inicial.nome} erro={campos.nome} autoFocus={!inicial.nome} />}
      <Campo rotulo="E-mail" name="email" type="email" autoComplete={criando ? 'email' : 'username'} inputMode="email"
        defaultValue={inicial.email} erro={campos.email} autoFocus={criando ? Boolean(inicial.nome) : tela === 'esqueci' || !inicial.email} />
      {tela === 'entrar' && (
        <Campo rotulo="Senha" name="senha" type="password" autoComplete="current-password" erro={campos.senha} autoFocus={Boolean(inicial.email)} />
      )}
      {criando && <SenhaNova nome={digitado.nome} email={digitado.email} erros={campos} />}
      <button type="submit" className="botao" disabled={enviando}>{enviando ? (tela === 'entrar' ? 'Um momento...' : 'Enviando o código...') : BOTAO[tela]}</button>
      <div className="formulario-troca">
        {tela === 'entrar' && <button type="button" className="link" onClick={() => onMudarTela('esqueci', ler())}>Esqueci minha senha</button>}
        <p>
          {tela === 'entrar' ? 'Ainda não tem conta?' : criando ? 'Já tem conta?' : 'Lembrou da senha?'}{' '}
          <button type="button" className="link" onClick={() => onMudarTela(tela === 'entrar' ? 'criar' : 'entrar', ler())}>
            {tela === 'entrar' ? 'Criar conta' : 'Entrar'}
          </button>
        </p>
      </div>
    </form>
  )
}
