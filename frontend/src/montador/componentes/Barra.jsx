import { useState } from 'react'
import { brl, nomeNaFrase, numero, proximoPasso } from '../tipos'

// Fica presa embaixo: total, energia e o próximo passo.
export default function Barra({ montagem, pulados, query, salva, onAbrir, onSalvar }) {
  if (!montagem) return null
  const { total, consumoWatts, fonteRecomendadaWatts, pecas } = montagem
  const proxima = proximoPasso(montagem, pulados)

  return (
    <footer className="barra">
      <div className="barra-dentro">
        <div className="total">
          <strong>{brl(total)}</strong>
          <small>{salva ? `${salva.nome}, preços ilustrativos` : 'Preços ilustrativos'}</small>
        </div>
        {consumoWatts > 0 && (
          <Energia consumo={consumoWatts} recomendada={fonteRecomendadaWatts}
            fonte={numero(pecas.find(p => p.tipo === 'FONTE'), 'Potência')} />
        )}
        <div className="acoes">
          {pecas.length > 0 && <CopiarLink query={query} />}
          {pecas.length > 0 && (
            <button type="button" className={proxima ? 'botao contorno-botao' : 'botao'} onClick={onSalvar}>Salvar montagem</button>
          )}
          {proxima && (
            <button type="button" className="botao" onClick={() => onAbrir(proxima.id)}>
              Escolher {proxima.artigo} {nomeNaFrase(proxima)}
            </button>
          )}
        </div>
      </div>
    </footer>
  )
}

// A escala vai até a maior das potências; o risco marca o recomendado.
function Energia({ consumo, recomendada, fonte }) {
  const maximo = Math.max(consumo, recomendada, fonte)
  const pct = w => `${(w / maximo) * 100}%`
  const nivel = !fonte ? '' : fonte < consumo ? 'ERRO' : fonte < recomendada ? 'AVISO' : 'OK'
  return (
    <div className={`energia ${nivel}`}>
      <p>
        <span>Consumo <strong>{consumo} W</strong></span>
        <span>
          {fonte > 0 && <>Fonte <strong>{fonte} W</strong>, </>}
          {fonte > 0 ? 'recomendado' : 'Fonte recomendada'} <strong>{recomendada} W</strong>
        </span>
      </p>
      <div className="medidor" aria-hidden="true">
        {fonte > 0 && <i className="medidor-fonte" style={{ width: pct(fonte) }} />}
        <i className="medidor-consumo" style={{ width: pct(consumo) }} />
        <i className="medidor-marca" style={{ left: pct(recomendada) }} />
      </div>
    </div>
  )
}

function CopiarLink({ query }) {
  const [texto, setTexto] = useState('Copiar link')

  async function copiar() {
    try {
      await navigator.clipboard.writeText(`${window.location.origin}${window.location.pathname}?${query}`)
      setTexto('Link copiado')
    } catch {
      setTexto('Copie pela barra de endereço')
    }
    setTimeout(() => setTexto('Copiar link'), 2500)
  }

  return (
    <button type="button" className="botao contorno-botao" onClick={copiar} aria-live="polite">
      {texto}
    </button>
  )
}
