import Janela from '../componentes/Janela'
import { useFluxoDaConta } from './useFluxoDaConta'

// O login por cima da tela, para quem está no meio de alguma coisa.
export default function JanelaDaConta({ recado, onPronto, onFechar }) {
  const { titulo, texto, corpo } = useFluxoDaConta({ primeira: 'entrar', onPronto })
  return (
    <Janela titulo={titulo} tituloId="conta-titulo" comFormulario onFechar={onFechar}>
      <p>{texto ?? recado}</p>
      {corpo}
      <button type="button" className="link" onClick={onFechar}>Agora não</button>
    </Janela>
  )
}
