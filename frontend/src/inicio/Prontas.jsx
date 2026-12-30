import { useState } from 'react'
import { Link } from 'react-router'
import Foto from '../componentes/Foto'
import { useNaTela } from '../componentes/useNaTela'
import { enderecoDe, selecaoDe } from '../montador/hooks/useSelecao'
import { brl, kitsDe, nomeComKits, pecaDe, tipoPorId } from '../montador/tipos'

const COMPARADAS = ['PROCESSADOR', 'PLACA_DE_VIDEO', 'MEMORIA', 'ARMAZENAMENTO']

// As três ficam lado a lado para comparar. A escolhida mostra todas as peças na bancada.
export default function Prontas({ busca: { dados, erro, tentarDeNovo } }) {
  const [aberta, setAberta] = useState(0)
  const prontas = dados ?? []
  return (
    <section id="prontas" className="prontas" aria-labelledby="prontas-titulo">
      <div className="prontas-topo">
        <h2 id="prontas-titulo">Três montagens para começar</h2>
        <p>Completas e já conferidas. Abra uma no montador e troque o que quiser.</p>
      </div>
      {erro && (
        <div className="faixa erro" role="alert">
          <p>{erro}</p>
          <button type="button" className="botao pequeno" onClick={tentarDeNovo}>Tentar de novo</button>
        </div>
      )}
      <div className="prontas-lista" aria-busy={!dados && !erro}>
        {prontas.map((p, i) => <Pronta key={p.nome} pronta={p} aberta={i === aberta} onAbrir={() => setAberta(i)} />)}
        {prontas.length > 0 && <Arranjo key={aberta} numero={aberta + 1} montagem={prontas[aberta].montagem} />}
      </div>
    </section>
  )
}

function Pronta({ pronta: { nome, para, montagem }, aberta, onAbrir }) {
  return (
    <article className={`pronta ${aberta ? 'aberta' : ''}`}>
      <h3>
        <button type="button" aria-pressed={aberta} onClick={onAbrir}>
          {nome}<span className="preco">{brl(montagem.total)}</span>
        </button>
      </h3>
      <div className="pronta-dados">
        <p>{para}</p>
        <dl>
          {COMPARADAS.map(tipo => {
            const peca = pecaDe(montagem, tipo)
            return (
              <div key={tipo}>
                <dt>{tipoPorId(tipo).nome}</dt>
                <dd>{peca ? nomeComKits(montagem, peca) : 'Vídeo do processador'}</dd>
              </div>
            )
          })}
        </dl>
        <Link className={`botao ${aberta ? '' : 'segundo'}`} to={`/montador${enderecoDe(selecaoDe(montagem))}`}
          aria-label={`Abrir no montador a montagem ${nome}`}>Abrir no montador</Link>
      </div>
    </article>
  )
}

// Todas as peças arrumadas em esquadro, como em foto de oficina. As posições estão em arranjo.css.
// Elas pousam tortas e se alinham, quando a pessoa chega nesta parte e a cada troca.
function Arranjo({ numero, montagem }) {
  const [bancada, visto] = useNaTela({ umaVez: true, quanto: 0.2 })
  return (
    <div ref={bancada} className={`arranjo m${numero} ${visto ? 'visto' : ''}`} aria-hidden="true">
      {montagem.pecas.flatMap((p, ordem) => Array.from({ length: kitsDe(montagem, p) }, (_, i) => (
        <span key={`${p.codigo}-${i}`} className={`no-arranjo ${p.tipo}`} style={{ '--n': i, '--ordem': ordem + i }}><Foto peca={p} prioridade /></span>
      )))}
    </div>
  )
}
