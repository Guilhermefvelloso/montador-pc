import { Link, useParams } from 'react-router'
import { brl, comArtigo, numero, pecaDe, proximoPasso, tipoPorSlug } from '../tipos'

// Presa embaixo em todas as telas do montador: total, energia, veredito e o próximo passo.
export default function Resumo({ montagem, pulados, salva, irPara, onSalvar }) {
  const { tipo: aberto } = useParams()
  if (!montagem) return <footer className="resumo" aria-busy="true" />
  const { total, consumoWatts, fonteRecomendadaWatts, pecas } = montagem
  const proximo = proximoPasso(montagem, pulados)
  const jaEstaNele = proximo && tipoPorSlug(aberto)?.id === proximo.id

  return (
    <footer className="resumo" aria-label="Resumo da montagem">
      <div className="resumo-total">
        <strong className="preco">{brl(total)}</strong>
        <small>{salva ? `${salva.nome}, preços ilustrativos` : 'Preços ilustrativos'}</small>
      </div>
      <Energia consumo={consumoWatts} recomendada={fonteRecomendadaWatts} fonte={numero(pecaDe(montagem, 'FONTE'), 'Potência')} />
      <Veredito montagem={montagem} />
      <div className="resumo-acoes">
        <button type="button" className={`botao ${proximo ? 'segundo' : ''}`} disabled={pecas.length === 0} onClick={onSalvar}>
          <span>Salvar<span className="so-no-largo"> montagem</span></span>
        </button>
        {proximo && !jaEstaNele && <Link className="botao" to={irPara(proximo.id)}>Escolher {comArtigo(proximo)}</Link>}
        {jaEstaNele && <p className="resumo-passo"><small>Próximo passo</small>{proximo.nome}</p>}
      </div>
    </footer>
  )
}

// A escala vai até a maior das potências; o risco marca o recomendado.
function Energia({ consumo, recomendada, fonte }) {
  const maximo = Math.max(consumo, recomendada, fonte)
  const pct = w => `${(w / maximo) * 100}%`
  const nivel = !fonte ? '' : fonte < consumo ? 'erro' : fonte < recomendada ? 'aviso' : 'ok'
  return (
    <div className={`energia ${nivel}`}>
      <dl>
        <div><dt>Consumo</dt><dd>{consumo > 0 ? `${consumo} W` : '0 W'}</dd></div>
        <div><dt>Fonte recomendada</dt><dd>{consumo > 0 ? `${recomendada} W` : 'a calcular'}</dd></div>
        {fonte > 0 && <div><dt>Sua fonte</dt><dd className="energia-fonte">{fonte} W</dd></div>}
      </dl>
      {consumo > 0 && (
        <div className="medidor" aria-hidden="true">
          {fonte > 0 && <i className="medidor-fonte" style={{ width: pct(fonte) }} />}
          <i className="medidor-consumo" style={{ width: pct(consumo) }} />
          <i className="medidor-marca" style={{ left: pct(recomendada) }} />
        </div>
      )}
    </div>
  )
}

function Veredito({ montagem: { pecas, situacao, completa, faltando } }) {
  let titulo = 'Tudo encaixa até aqui'
  let apoio = faltando.length === 1 ? 'Falta 1 peça' : `Faltam ${faltando.length} peças`
  if (pecas.length === 0) titulo = 'Nenhuma peça ainda'
  if (situacao === 'COM_AVISOS') titulo = 'Encaixa, com atenção'
  if (completa) apoio = situacao === 'COMPATIVEL' ? 'O PC está completo' : 'O PC está completo, veja o aviso'
  if (completa && situacao === 'COMPATIVEL') titulo = 'Tudo encaixa'
  if (situacao === 'INCOMPATIVEL') {
    titulo = 'Não encaixa'
    apoio = 'Troque uma das peças'
  }
  return (
    <p className={`veredito ${pecas.length ? situacao : ''}`} aria-live="polite">
      <strong>{titulo}</strong>
      <small>{apoio}</small>
    </p>
  )
}
