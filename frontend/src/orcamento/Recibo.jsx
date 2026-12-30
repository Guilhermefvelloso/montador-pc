import Foto from '../componentes/Foto'
import { brl, kitsDe, nomeComKits, tipoPorId } from '../montador/tipos'

const inteiro = new Intl.NumberFormat('pt-BR', { style: 'percent', maximumFractionDigits: 0 })
const porcento = parte => (parte < 0.01 ? 'menos de 1%' : inteiro.format(parte))

// Para onde foi o dinheiro: da peça mais cara para a mais barata, e o que sobrou.
// Todas as barras usam a mesma escala; a mais comprida é a da peça mais cara.
export default function Recibo({ montagem, orcamento, sobra }) {
  const linhas = montagem.pecas
    .map(peca => ({ peca, valor: peca.preco * kitsDe(montagem, peca) }))
    .sort((a, b) => b.valor - a.valor)
  const maior = Math.max(linhas[0].valor, sobra)
  return (
    <section className="recibo" aria-labelledby="recibo-titulo">
      <h3 id="recibo-titulo">Para onde vai o dinheiro</h3>
      <ul>
        {linhas.map(({ peca, valor }) => (
          <li key={peca.codigo} style={{ '--parte': valor / maior }}>
            <Foto peca={peca} prioridade />
            <p><small>{tipoPorId(peca.tipo).nome}</small>{nomeComKits(montagem, peca)}</p>
            <Valor valor={valor} parte={valor / orcamento} />
          </li>
        ))}
        {sobra > 0 && (
          <li className="sobra" style={{ '--parte': sobra / maior }}>
            <p>Sobra</p>
            <Valor valor={sobra} parte={sobra / orcamento} />
          </li>
        )}
      </ul>
    </section>
  )
}

function Valor({ valor, parte }) {
  return <p className="recibo-valor"><strong>{brl(valor)}</strong><small>{porcento(parte)}</small></p>
}
