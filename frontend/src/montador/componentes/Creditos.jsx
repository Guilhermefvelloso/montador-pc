import { useEffect, useRef } from 'react'
import { useBusca } from '../hooks/useBusca'
import { Credito } from './Detalhe'
import { creditoDe } from './Foto'

// As licenças pedem o nome do autor; aqui ficam todos juntos.
export default function Creditos({ onFechar }) {
  const ref = useRef(null)
  const { dados, erro } = useBusca('/pecas')
  useEffect(() => ref.current.showModal(), [])

  return (
    <dialog ref={ref} className="janela" aria-labelledby="creditos-titulo" onClose={onFechar}
      onClick={e => e.target === ref.current && ref.current.close()}>
      <div className="janela-dentro creditos">
        <h2 id="creditos-titulo">Créditos das fotos</h2>
        <p>Algumas fotos aparecem cortadas para caber nos cartões. A original está no link do autor.</p>
        {erro && <p>{erro}</p>}
        <ul>
          <li><strong>PC montado (escurecida até as peças serem escolhidas)</strong><span><Credito credito={creditoDe('pc-montado')} /></span></li>
          {(dados ?? []).filter(p => creditoDe(p.codigo)).map(p => (
            <li key={p.codigo}><strong>{p.marca} {p.nome}</strong><span><Credito credito={creditoDe(p.codigo)} /></span></li>
          ))}
        </ul>
        <button type="button" className="botao" onClick={() => ref.current.close()}>Fechar</button>
      </div>
    </dialog>
  )
}
