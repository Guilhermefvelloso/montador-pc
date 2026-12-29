import { useState } from 'react'
import Campo from '../componentes/Campo'
import Janela from '../componentes/Janela'
import { useConta } from './conta'

export default function ApagarConta({ onFechar, onPronto }) {
  const { apagarConta } = useConta()
  const [erro, setErro] = useState(null)

  async function confirmar(e) {
    e.preventDefault()
    try {
      await apagarConta(new FormData(e.currentTarget).get('senha'))
      onPronto()
    } catch (falha) {
      setErro(falha.campos?.senha ?? falha.message)
    }
  }

  return (
    <Janela titulo="Apagar minha conta" tituloId="apagar-titulo" comFormulario onFechar={onFechar}>
      <p>A conta e todas as montagens salvas somem de vez. Não dá para desfazer.</p>
      <form className="formulario" onSubmit={confirmar} noValidate>
        <Campo rotulo="Sua senha, para confirmar" name="senha" type="password" autoComplete="current-password" erro={erro} autoFocus />
        <button type="submit" className="botao perigo">Apagar a conta e as montagens</button>
        <button type="button" className="link" onClick={onFechar}>Cancelar</button>
      </form>
    </Janela>
  )
}
