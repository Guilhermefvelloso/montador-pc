import { useRef, useState } from 'react'
import { semErroDe } from '../componentes/semErroDe'
import { LoginCancelado, useConta } from '../conta/conta'

// O que todo formulário daqui faz: envia, mostra o erro no campo certo e, se a sessão venceu, pede o login e continua.
export function useEnvio(acao, onPronto) {
  const { comLogin } = useConta()
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)
  const form = useRef(null)

  async function enviar(e) {
    e.preventDefault()
    const { repetida, ...dados } = Object.fromEntries(new FormData(form.current))
    if (repetida !== undefined && repetida !== dados.senha) {
      setErro({ campos: { repetida: 'As duas senhas precisam ser iguais.' } })
      form.current.elements.repetida.focus()
      return
    }
    setErro(null)
    setEnviando(true)
    try {
      const resposta = await comLogin(() => acao(dados), 'Entre para mudar a sua conta.')
      setEnviando(false)
      onPronto(resposta)
    } catch (falha) {
      setEnviando(false)
      if (falha instanceof LoginCancelado) return
      setErro(falha)
      const campo = Object.keys(falha.campos ?? {})[0]
      if (campo) form.current?.elements[campo]?.focus()
    }
  }

  const aoDigitar = ({ target: { name } }) => setErro(atual => semErroDe(atual, name))

  const campos = erro?.campos ?? {}
  return { form, enviar, aoDigitar, enviando, campos, erro: erro && Object.keys(campos).length === 0 ? erro.message : null }
}
