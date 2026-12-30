import { createContext, useContext } from 'react'

export const ContextoDaConta = createContext(null)

// conta: undefined enquanto não sabemos, null para visitante ou { nome, email }
// codigo: o que falta digitar neste navegador, { para, email, liberadoEm }, ou null
// cadastro: false quando o site não tem como mandar e-mail
export const useConta = () => useContext(ContextoDaConta)

// A pessoa fechou o login sem entrar: quem pediu fica como estava, sem mostrar erro
export class LoginCancelado extends Error {}
