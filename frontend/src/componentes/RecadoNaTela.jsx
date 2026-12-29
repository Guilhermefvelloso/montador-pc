import { useSyncExternalStore } from 'react'
import { assinar, fecharRecado, recadoAtual } from './recado'

// Aviso curto no pé da tela, com uma ação opcional. Qualquer parte do site chama avisar().
export default function RecadoNaTela() {
  const recado = useSyncExternalStore(assinar, recadoAtual)
  return (
    <div className="recado-flutuante" role="status">
      {recado && (
        <p key={recado.id}>
          {recado.texto}
          {recado.acao && (
            <button type="button" onClick={() => { fecharRecado(); recado.acao() }}>{recado.rotulo}</button>
          )}
        </p>
      )}
    </div>
  )
}
