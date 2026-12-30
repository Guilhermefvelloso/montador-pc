import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { buscar, enviar } from '../api/http'
import { ContextoDaConta, LoginCancelado } from './conta'
import { jaEntrou, lembrarSeEntrou } from './jaEntrou'
import JanelaDaConta from './JanelaDaConta'

export default function ProvedorDaConta({ children }) {
  const [conta, setConta] = useState(() => (jaEntrou() ? undefined : null))
  const [codigo, setCodigo] = useState(null)
  const [cadastro, setCadastro] = useState(true)
  const [pedido, setPedido] = useState(null) // login pedido no meio de uma ação
  const mudou = useRef(false)

  const mudarConta = useCallback(nova => {
    mudou.current = true
    lembrarSeEntrou(nova)
    setConta(nova)
  }, [])

  // Quase toda resposta da conta diz o estado inteiro: quem está logado e o código que falta digitar
  const mudarSessao = useCallback(nova => {
    mudarConta(nova.conta)
    setCodigo(nova.codigo && { ...nova.codigo, liberadoEm: Date.now() + nova.codigo.reenviarEm * 1000 })
    setCadastro(nova.cadastro)
    return nova.conta
  }, [mudarConta])

  // Se a pessoa entrar antes de esta resposta chegar, a resposta já não vale
  useEffect(() => {
    const controller = new AbortController()
    buscar('/sessao', controller.signal)
      .then(s => { if (!mudou.current) mudarSessao(s) })
      .catch(e => { if (e.name !== 'AbortError' && !mudou.current) setConta(null) })
    return () => controller.abort()
  }, [mudarSessao])

  // Estes três respondem a conta de quem entrou, ou nada quando falta o código
  const entrar = useCallback(async dados => mudarSessao(await enviar('POST', '/sessao', dados)), [mudarSessao])
  const pedirConta = useCallback(async dados => mudarSessao(await enviar('POST', '/conta', dados)), [mudarSessao])
  const esqueciASenha = useCallback(async dados => mudarSessao(await enviar('POST', '/senha/codigo', dados)), [mudarSessao])

  // aoAcertar: a tela mostra que o código está certo antes de sair de cena
  const confirmarCodigo = useCallback(async (numeros, aoAcertar) => {
    const nova = await enviar('POST', '/conta/confirmacao', { codigo: numeros })
    await aoAcertar()
    return mudarSessao(nova)
  }, [mudarSessao])
  const confirmarEmailNovo = useCallback(async (numeros, aoAcertar) => {
    const nova = await enviar('POST', '/conta/email/confirmacao', { codigo: numeros })
    await aoAcertar()
    return mudarSessao(nova)
  }, [mudarSessao])
  const trocarNome = useCallback(async nome => mudarSessao(await enviar('PATCH', '/conta', { nome })), [mudarSessao])
  const pedirEmailNovo = useCallback(async dados => mudarSessao(await enviar('POST', '/conta/email', dados)), [mudarSessao])
  const trocarSenha = useCallback(async dados => mudarSessao(await enviar('PUT', '/conta/senha', dados)), [mudarSessao])
  const reenviarCodigo = useCallback(async () => mudarSessao(await enviar('POST', '/codigo')), [mudarSessao])

  const desistirDoCodigo = useCallback(async () => {
    setCodigo(null)
    await enviar('DELETE', '/codigo')
  }, [])

  const trocarSenhaEsquecida = useCallback(async (numeros, senha, aoAcertar) => {
    await enviar('POST', '/senha', { codigo: numeros, senha })
    await aoAcertar()
    mudarConta(null)
    setCodigo(null)
  }, [mudarConta])

  const sair = useCallback(async () => {
    await enviar('DELETE', '/sessao')
    mudarConta(null)
  }, [mudarConta])

  const apagarConta = useCallback(async senha => {
    await enviar('POST', '/conta/exclusao', { senha })
    mudarConta(null)
  }, [mudarConta])

  // Roda a ação com a pessoa logada. Sem login, ou se a sessão venceu, abre o login
  // por cima da tela e continua de onde parou assim que ela entrar.
  const comLogin = useCallback(async (acao, motivo) => {
    let recado = motivo
    if (conta !== null) {
      try {
        return await acao()
      } catch (e) {
        if (e.status !== 401) throw e
        mudarConta(null)
        recado = 'Sua sessão terminou. Entre de novo para continuar de onde parou.'
      }
    }
    return new Promise((resolve, reject) => {
      setPedido({
        recado,
        continuar: () => { setPedido(null); acao().then(resolve, reject) },
        cancelar: () => { setPedido(null); reject(new LoginCancelado()) },
      })
    })
  }, [conta, mudarConta])

  const valor = useMemo(() => ({
    conta, codigo, cadastro, entrar, pedirConta, esqueciASenha, confirmarCodigo, reenviarCodigo, desistirDoCodigo,
    trocarSenhaEsquecida, confirmarEmailNovo, trocarNome, pedirEmailNovo, trocarSenha, sair, apagarConta, comLogin,
  }), [conta, codigo, cadastro, entrar, pedirConta, esqueciASenha, confirmarCodigo, reenviarCodigo, desistirDoCodigo,
    trocarSenhaEsquecida, confirmarEmailNovo, trocarNome, pedirEmailNovo, trocarSenha, sair, apagarConta, comLogin])

  return (
    <ContextoDaConta value={valor}>
      {children}
      {pedido && <JanelaDaConta recado={pedido.recado} onPronto={pedido.continuar} onFechar={pedido.cancelar} />}
    </ContextoDaConta>
  )
}
