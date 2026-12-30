import { Link, useParams } from 'react-router'
import Contado from '../../componentes/Contado'
import { brl, comArtigo, proximoPasso, tipoPorSlug } from '../tipos'
import Energia from './Energia'

// Presa embaixo em todas as telas do montador: total, energia, veredito e o próximo passo.
export default function Resumo({ montagem, pulados, salva, irPara, onSalvar }) {
  const { tipo: aberto } = useParams()
  if (!montagem) return <footer className="resumo"><p className="espera" role="status">Abrindo a montagem...</p></footer>
  const { total, pecas } = montagem
  const proximo = proximoPasso(montagem, pulados)
  const jaEstaNele = proximo && tipoPorSlug(aberto)?.id === proximo.id

  return (
    <footer className="resumo" aria-label="Resumo da montagem">
      <div className="resumo-total">
        <strong className="preco"><Contado valor={total} formato={brl} /></strong>
        <small>{salva ? `${salva.nome}, preços ilustrativos` : 'Preços ilustrativos'}</small>
      </div>
      <Energia montagem={montagem} />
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
