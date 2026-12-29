import { useCallback, useEffect, useMemo, useState } from 'react'
import { buscar, enviar } from '../api/http'
import { ContextoDaConta, LoginCancelado } from './conta'
import JanelaDaConta from './JanelaDaConta'

export default function ProvedorDaConta({ children }) {
  const [conta, setConta] = useState(undefined)
  const [pedido, setPedido] = useState(null) // login pedido no meio de uma ação

  useEffect(() => {
    const controller = new AbortController()
    buscar('/sessao', controller.signal)
      .then(s => setConta(s.conta))
      .catch(e => { if (e.name !== 'AbortError') setConta(null) })
    return () => controller.abort()
  }, [])

  const entrar = useCallback(async dados => setConta((await enviar('POST', '/sessao', dados)).conta), [])
  const criarConta = useCallback(async dados => setConta((await enviar('POST', '/conta', dados)).conta), [])

  const sair = useCallback(async () => {
    await enviar('DELETE', '/sessao')
    setConta(null)
  }, [])

  const apagarConta = useCallback(async senha => {
    await enviar('POST', '/conta/exclusao', { senha })
    setConta(null)
  }, [])

  // Roda a ação com a pessoa logada. Sem login, ou se a sessão venceu, abre o login
  // por cima da tela e continua de onde parou assim que ela entrar.
  const comLogin = useCallback(async (acao, motivo) => {
    let recado = motivo
    if (conta !== null) {
      try {
        return await acao()
      } catch (e) {
        if (e.status !== 401) throw e
        setConta(null)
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
  }, [conta])

  const valor = useMemo(() => ({ conta, entrar, criarConta, sair, apagarConta, comLogin }),
    [conta, entrar, criarConta, sair, apagarConta, comLogin])

  return (
    <ContextoDaConta value={valor}>
      {children}
      {pedido && <JanelaDaConta recado={pedido.recado} onPronto={pedido.continuar} onFechar={pedido.cancelar} />}
    </ContextoDaConta>
  )
}
