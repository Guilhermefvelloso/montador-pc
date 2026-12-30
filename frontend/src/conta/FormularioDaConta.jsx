import { useRef, useState } from 'react'
import Campo from '../componentes/Campo'
import { useConta } from './conta'

// O mesmo formulário serve para entrar e para criar conta. Ao trocar, o e-mail digitado vai junto.
export default function FormularioDaConta({ criando, email, onTrocar, onPronto }) {
  const { entrar, criarConta } = useConta()
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)
  const form = useRef(null)
  const campos = erro?.campos ?? {}

  async function enviar(e) {
    e.preventDefault()
    const dados = Object.fromEntries(new FormData(form.current))
    setEnviando(true)
    setErro(null)
    try {
      await (criando ? criarConta(dados) : entrar(dados))
    } catch (falha) {
      setErro(falha)
      setEnviando(false)
      const comErro = [...form.current.elements].find(campo => falha.campos?.[campo.name])
      ;(comErro ?? form.current.elements[falha.status === 401 ? 'senha' : 'email']).focus()
      return
    }
    onPronto()
  }

  return (
    <form ref={form} className="formulario" onSubmit={enviar} noValidate>
      {erro && Object.keys(campos).length === 0 && <p className="faixa erro" role="alert">{erro.message}{!criando && erro.status === 401 && ' Se ainda não tem conta, crie uma abaixo.'}</p>}
      {criando && <Campo rotulo="Nome" name="nome" autoComplete="name" maxLength={80} erro={campos.nome} autoFocus />}
      <Campo rotulo="E-mail" name="email" type="email" autoComplete="email" inputMode="email" defaultValue={email}
        erro={campos.email} autoFocus={!criando && !email} />
      <Campo rotulo="Senha" name="senha" type="password" autoComplete={criando ? 'new-password' : 'current-password'}
        ajuda={criando ? 'Pelo menos 8 caracteres.' : undefined} erro={campos.senha} autoFocus={!criando && Boolean(email)} />
      <button type="submit" className="botao" disabled={enviando}>
        {enviando ? 'Um momento...' : criando ? 'Criar conta' : 'Entrar'}
      </button>
      <p className="formulario-troca">
        {criando ? 'Já tem conta?' : 'Ainda não tem conta?'}{' '}
        <button type="button" className="link" onClick={() => onTrocar(form.current.elements.email.value.trim())}>
          {criando ? 'Entrar' : 'Criar conta'}
        </button>
      </p>
    </form>
  )
}
