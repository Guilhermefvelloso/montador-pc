import { Link, Navigate, useSearchParams } from 'react-router'
import Credito from '../componentes/Credito'
import Foto, { fotoDe } from '../componentes/Foto'
import Rodape from '../componentes/Rodape'
import Topo from '../componentes/Topo'
import { useTitulo } from '../componentes/useTitulo'
import { useBusca } from '../montador/hooks/useBusca'
import { enderecoDe, selecaoDe } from '../montador/hooks/useSelecao'
import { brl, kitsDe, nomeComKits, pecaDe, TIPOS } from '../montador/tipos'
import { caminhoDoMontador, temMontagemAberta } from '../montador/ultimaMontagem'
import FormularioDoOrcamento from '../orcamento/FormularioDoOrcamento'

export default function Inicio() {
  useTitulo(null)
  const [params] = useSearchParams()
  // Links de antes do site ter página inicial: a montagem ficava em "/?processador=..."
  if (TIPOS.some(t => params.has(t.campo))) return <Navigate to={`/montador?${params}`} replace />

  return (
    <>
      <div className="capa">
        <img className="capa-foto" src={fotoDe('capa')} alt="" fetchPriority="high" />
        <Topo sobreFoto />
        <main id="conteudo" tabIndex={-1} className="capa-texto">
          <h1>Monte seu PC sem comprar peça errada.</h1>
          <p>Escolha as peças e veja na hora se elas encaixam, quanto o PC consome e quanto custa.</p>
          <p className="acoes">
            <Link className="botao grande" to={caminhoDoMontador()}>{temMontagemAberta() ? 'Continuar minha montagem' : 'Montar meu PC'}</Link>
            <a className="link" href="#prontas">Ver montagens prontas</a>
          </p>
        </main>
        <Credito nome="capa" />
      </div>
      <PeloValor />
      <Prontas />
      <Conferencias />
      <Rodape />
    </>
  )
}

function PeloValor() {
  return (
    <section className="pelo-valor" aria-labelledby="valor-titulo">
      <div className="pelo-valor-topo">
        <h2 id="valor-titulo">Quanto você quer gastar?</h2>
        <p>O site escolhe um PC completo que cabe no valor. Depois você troca o que quiser.</p>
      </div>
      <FormularioDoOrcamento />
    </section>
  )
}

const COMPARADAS = ['PROCESSADOR', 'PLACA_DE_VIDEO', 'MEMORIA', 'ARMAZENAMENTO']

function Prontas() {
  const { dados, erro, tentarDeNovo } = useBusca('/montagem/prontas')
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
      <div className="prontas-lista" aria-busy={!dados}>
        {(dados ?? []).map(p => <Pronta key={p.nome} pronta={p} />)}
      </div>
    </section>
  )
}

function Pronta({ pronta: { nome, para, montagem } }) {
  const abrir = `/montador${enderecoDe(selecaoDe(montagem))}`
  return (
    <article className="pronta">
      <Link className="arranjo" to={abrir} tabIndex={-1} aria-hidden="true">
        {montagem.pecas.flatMap(p => Array.from({ length: kitsDe(montagem, p) }, (_, i) => (
          <span key={`${p.codigo}-${i}`} className={`no-arranjo ${p.tipo}`} style={{ '--n': i }}><Foto peca={p} /></span>
        )))}
      </Link>
      <h3>{nome}</h3>
      <p className="pronta-para">{para}</p>
      <dl>
        {COMPARADAS.map(tipo => {
          const peca = pecaDe(montagem, tipo)
          return (
            <div key={tipo}>
              <dt>{TIPOS.find(t => t.id === tipo).nome}</dt>
              <dd>{peca ? nomeComKits(montagem, peca) : 'Vídeo do processador'}</dd>
            </div>
          )
        })}
      </dl>
      <p className="pronta-pe">
        <strong className="preco">{brl(montagem.total)}</strong>
        <Link className="botao segundo" to={abrir} aria-label={`Abrir a montagem ${nome} no montador`}>Abrir no montador</Link>
      </p>
    </article>
  )
}

const CONFERE = [
  ['Processador e placa-mãe', 'Mesmo soquete, e o chipset aceita o processador.'],
  ['Memória', 'O tipo certo, quantos pentes cabem e o máximo que a placa aceita.'],
  ['Placa de vídeo', 'Se o comprimento cabe no gabinete.'],
  ['Fonte', 'Se dá conta do consumo com folga e do mínimo que a placa de vídeo pede.'],
  ['SSD', 'Se a placa-mãe aproveita a velocidade dele.'],
  ['Gabinete e ventoinhas', 'Se a placa-mãe e as ventoinhas cabem e se o ar circula.'],
]
const EXEMPLO = 'processador=core-i5-12400f&placaMae=asus-tuf-b450-plus'

// O exemplo ao lado é de verdade: a resposta vem da mesma API que confere as montagens
function Conferencias() {
  const { dados } = useBusca(`/montagem?${EXEMPLO}`)
  const problema = dados?.problemas[0]
  return (
    <section className="conferencias" aria-labelledby="confere-titulo">
      <div>
        <h2 id="confere-titulo">O que o site confere</h2>
        <dl>
          {CONFERE.map(([oque, como]) => <div key={oque}><dt>{oque}</dt><dd>{como}</dd></div>)}
        </dl>
      </div>
      {problema && (
        <figure className="exemplo">
          <div className="exemplo-pecas">
            {dados.pecas.map(p => <span key={p.codigo}><Foto peca={p} /><small>{p.nome}</small></span>)}
          </div>
          <figcaption>
            <strong>{problema.titulo}</strong>
            <p>{problema.mensagem}</p>
            <Link className="link" to={`/montador?${EXEMPLO}`}>Ver este exemplo no montador</Link>
          </figcaption>
        </figure>
      )}
    </section>
  )
}
