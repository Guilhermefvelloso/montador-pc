import { estadoDaPeca, TEXTO_DO_ESTADO, textoVazio, TIPOS } from '../tipos'
import Foto from './Foto'

// As fotos das peças escolhidas, ao lado do PC montado. Clicar abre a lista daquele tipo.
export default function Mural({ montagem, aberto, onAbrir }) {
  return (
    <div className="mural">
      {TIPOS.map(tipo => {
        const peca = montagem?.pecas.find(p => p.tipo === tipo.id)
        const estado = estadoDaPeca(montagem, tipo.id)
        const kits = tipo.id === 'MEMORIA' && montagem?.kitsDeMemoria > 1 ? `${montagem.kitsDeMemoria} x ` : ''
        return (
          <button key={tipo.id} type="button" onClick={() => onAbrir(tipo.id)}
            className={`quadro ${estado} ${aberto === tipo.id ? 'ativo' : ''}`}>
            <Foto key={peca?.codigo ?? 'vazio'} tipo={tipo.id} peca={peca} />
            <span className="quadro-nome">
              <small>{tipo.nome}</small>
              <strong>{peca ? kits + peca.nome : textoVazio(montagem, tipo.id)}</strong>
              {peca && <span className="so-leitor">{TEXTO_DO_ESTADO[estado]}</span>}
            </span>
          </button>
        )
      })}
    </div>
  )
}
