import { Link, useParams } from 'react-router'
import { LegendaDaFoto } from '../componentes/Credito'
import Foto from '../componentes/Foto'
import { useTitulo } from '../componentes/useTitulo'
import { ConteudoNaoEncontrado } from '../paginas/NaoEncontrada'
import Encaixe from './componentes/Encaixe'
import Kits from './componentes/Kits'
import PalcoLateral from './componentes/PalcoLateral'
import { useMontador } from './contexto'
import { useBusca } from './hooks/useBusca'
import { brl, tipoPorSlug } from './tipos'
import { BotaoDeEscolher } from './Vitrine'

// A peça de perto, com a ficha completa e o crédito da foto.
export default function PaginaDaPeca() {
  const { tipo: slug, codigo } = useParams()
  const tipo = tipoPorSlug(slug)
  if (!tipo) return <ConteudoNaoEncontrado />
  return (
    <div className="com-lateral">
      <PalcoLateral tipo={tipo} />
      <Peca key={codigo} tipo={tipo} codigo={codigo} />
    </div>
  )
}

function Peca({ tipo, codigo }) {
  const { montagem, selecao, query, escolher, mudarKits, irPara } = useMontador()
  const { dados, erro, tentarDeNovo } = useBusca(`/montagem/opcoes/${tipo.id}?${query}`)
  const opcao = dados?.find(o => o.peca.codigo === codigo)
  useTitulo(opcao && `${opcao.peca.marca} ${opcao.peca.nome}`)

  const voltar = (
    <Link className="link voltar" to={irPara(tipo.id)}>
      <svg viewBox="0 0 16 16" aria-hidden="true"><path d="M10 3L5 8l5 5" /></svg>
      Ver {tipo.todos.startsWith('os') ? 'todos' : 'todas'} {tipo.todos}
    </Link>
  )
  if (erro) {
    return (
      <section className="ficha">
        <div className="faixa erro" role="alert">
          <p>{erro}</p>
          <button type="button" className="botao pequeno" onClick={tentarDeNovo}>Tentar de novo</button>
        </div>
      </section>
    )
  }
  if (!dados) return <section className="ficha" aria-busy="true" />
  if (!opcao) {
    return (
      <section className="ficha">
        <div className="sem-nada">
          <h1>Esta peça não está no catálogo</h1>
          <p>O endereço pode estar errado, ou a peça saiu do catálogo.</p>
          {voltar}
        </div>
      </section>
    )
  }

  const { peca, situacao } = opcao
  const escolhida = selecao[tipo.campo] === codigo
  return (
    <section className="ficha" aria-labelledby="ficha-nome">
      {voltar}
      <figure>
        <span className="ficha-foto">
          <Foto peca={peca} prioridade />
          {escolhida && <span className="na-montagem"><i className="pino" />Na sua montagem</span>}
        </span>
        <figcaption><LegendaDaFoto peca={peca} /></figcaption>
      </figure>
      <div className="ficha-dados">
        <p className="marca-da-peca">{peca.marca}</p>
        <h1 id="ficha-nome">{peca.nome}</h1>
        <p className="ficha-preco"><strong className="preco">{brl(peca.preco)}</strong><small>Preço ilustrativo</small></p>
        <Encaixe opcao={opcao} temOutras={!escolhida && (montagem?.pecas.some(p => p.tipo !== tipo.id) ?? false)} />
        <div className="ficha-acoes">
          <BotaoDeEscolher peca={peca} escolhida={escolhida} naoServe={situacao === 'INCOMPATIVEL'}
            onClick={() => escolher(tipo.campo, escolhida ? undefined : codigo)} />
          {tipo.id === 'MEMORIA' && escolhida && <Kits kits={selecao.kits} onKits={mudarKits} />}
        </div>
        <dl className="ficha-lista">
          {peca.especificacoes.map(e => <div key={e.nome}><dt>{e.nome}</dt><dd>{e.valor}</dd></div>)}
        </dl>
      </div>
    </section>
  )
}
