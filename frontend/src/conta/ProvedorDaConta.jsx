import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { buscar, enviar } from '../api/http'
import { ContextoDaConta, LoginCancelado } from './conta'
import { jaEntrou, lembrarSeEntrou } from './jaEntrou'
import JanelaDaConta from './JanelaDaConta'

export default function ProvedorDaConta({ children }) {
  const [conta, setConta] = useState(() => (jaEntrou() ? undefined : null))
  const [pedido, setPedido] = useState(null) // login pedido no meio de uma ação
  const mudou = useRef(false)

  const mudarConta = useCallback(nova => {
    mudou.current = true
    lembrarSeEntrou(nova)
    setConta(nova)
  }, [])

  // Se a pessoa entrar antes de esta resposta chegar, a resposta já não vale
  useEffect(() => {
    const controller = new AbortController()
    buscar('/sessao', controller.signal)
      .then(s => { if (!mudou.current) mudarConta(s.conta) })
      .catch(e => { if (e.name !== 'AbortError' && !mudou.current) setConta(null) })
    return () => controller.abort()
  }, [mudarConta])

  const entrar = useCallback(async dados => mudarConta((await enviar('POST', '/sessao', dados)).conta), [mudarConta])
  const criarConta = useCallback(async dados => mudarConta((await enviar('POST', '/conta', dados)).conta), [mudarConta])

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

  const valor = useMemo(() => ({ conta, entrar, criarConta, sair, apagarConta, comLogin }),
    [conta, entrar, criarConta, sair, apagarConta, comLogin])

  return (
    <ContextoDaConta value={valor}>
      {children}
      {pedido && <JanelaDaConta recado={pedido.recado} onPronto={pedido.continuar} onFechar={pedido.cancelar} />}
    </ContextoDaConta>
  )
}
