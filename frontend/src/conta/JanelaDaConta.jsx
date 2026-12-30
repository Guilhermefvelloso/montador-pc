import { useState } from 'react'
import Janela from '../componentes/Janela'
import FormularioDaConta from './FormularioDaConta'

// O login por cima da tela, para quem está no meio de alguma coisa.
export default function JanelaDaConta({ recado, onPronto, onFechar }) {
  const [criando, setCriando] = useState(false)
  const [email, setEmail] = useState('')

  function trocar(digitado) {
    setEmail(digitado)
    setCriando(c => !c)
  }

  return (
    <Janela titulo={criando ? 'Criar conta' : 'Entrar'} tituloId="conta-titulo" comFormulario onFechar={onFechar}>
      <p>{recado}</p>
      <FormularioDaConta key={String(criando)} criando={criando} email={email} onTrocar={trocar} onPronto={onPronto} />
      <button type="button" className="link" onClick={onFechar}>Agora não</button>
    </Janela>
  )
}
