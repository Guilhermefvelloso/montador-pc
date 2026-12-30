import { Link, useParams } from 'react-router'
import { LegendaDaFoto } from '../componentes/Credito'
import Foto from '../componentes/Foto'
import { useTitulo } from '../componentes/useTitulo'
import { ConteudoNaoEncontrado } from '../paginas/NaoEncontrada'
import BotaoDeEscolher from './componentes/BotaoDeEscolher'
import Encaixe from './componentes/Encaixe'
import Kits from './componentes/Kits'
import PalcoLateral from './componentes/PalcoLateral'
import { useMontador } from './contexto'
import { useBusca } from './hooks/useBusca'
import { brl, emOrdem, espec, naoServe, pecaDe, tipoPorSlug } from './tipos'
import { voar } from './voo'

// A peça de perto, com a ficha completa e o crédito da foto.
export default function PaginaDaPeca() {
  const { tipo: slug, codigo } = useParams()
  const tipo = tipoPorSlug(slug)
  if (!tipo) return <ConteudoNaoEncontrado />
  return (
    <div className="com-lateral">
      <PalcoLateral tipo={tipo} daPeca />
      <Peca tipo={tipo} codigo={codigo} />
    </div>
  )
}

function Peca({ tipo, codigo }) {
  const { montagem, selecao, query, escolher, mudarKits, irPara } = useMontador()
  const { dados, erro, tentarDeNovo } = useBusca(`/montagem/opcoes/${tipo.id}?${query}`)
  const fila = emOrdem(dados ?? [])
  const lugar = fila.findIndex(o => o.peca.codigo === codigo)
  const opcao = fila[lugar]
  useTitulo(opcao && `${opcao.peca.marca} ${opcao.peca.nome}`)

  const voltar = (
    <Link className="link voltar" to={irPara(tipo.id)}>
      <Seta />Ver {tipo.todos.startsWith('os') ? 'todos' : 'todas'} {tipo.todos}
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
  const foto = (
    <figure key={codigo} className={tipo.id}>
      <span className="ficha-foto"><Foto peca={{ codigo, tipo: tipo.id }} prioridade /></span>
      <figcaption><LegendaDaFoto codigo={codigo} /></figcaption>
    </figure>
  )
  if (!dados) {
    return (
      <section className="ficha">
        <div className="ficha-caminho">{voltar}</div>
        {foto}
        <p className="ficha-dados espera" role="status">Abrindo a peça...</p>
      </section>
    )
  }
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

  const { peca } = opcao
  const escolhida = selecao[tipo.campo] === codigo
  const daMontagem = pecaDe(montagem, tipo.id)
  return (
    <section className="ficha" aria-labelledby="ficha-nome">
      <nav className="ficha-caminho" aria-label={`Catálogo: ${tipo.nome}`}>
        {voltar}
        <ul className="ficha-fila">
          {fila.map(o => (
            <li key={o.peca.codigo}>
              <Link to={irPara(tipo.id, o.peca.codigo)} replace title={o.peca.nome} aria-label={`${o.peca.nome}, ${brl(o.peca.preco)}`}
                aria-current={o === opcao ? 'page' : undefined} className={naoServe(o) ? 'nao-serve' : ''}>
                <Foto peca={o.peca} prioridade />
              </Link>
            </li>
          ))}
        </ul>
        <Vizinha opcao={fila[lugar - 1]} irPara={irPara} tipo={tipo} rotulo="Anterior" />
        <Vizinha opcao={fila[lugar + 1]} irPara={irPara} tipo={tipo} rotulo="Próxima" depois />
      </nav>
      {foto}
      <div className="ficha-dados">
        <p className="marca-da-peca">{peca.marca}</p>
        <h1 id="ficha-nome">{peca.nome}</h1>
        <p className="ficha-preco"><strong className="preco">{brl(peca.preco)}</strong><small>Preço ilustrativo</small></p>
        {escolhida && <p className="na-montagem"><i className="pino" />Na sua montagem</p>}
        <Encaixe opcao={opcao} temOutras={!escolhida && (montagem?.pecas.some(p => p.tipo !== tipo.id) ?? false)} />
        <div className="ficha-acoes">
          <BotaoDeEscolher peca={peca} escolhida={escolhida} contra={naoServe(opcao)}
            onClick={e => {
              if (!escolhida) voar(e.currentTarget.closest('.ficha').querySelector('.ficha-foto .foto'), tipo.id)
              escolher(tipo.campo, escolhida ? undefined : codigo)
            }} />
          {tipo.id === 'MEMORIA' && escolhida && <Kits kits={selecao.kits} onKits={mudarKits} />}
        </div>
      </div>
      <Especificacoes peca={peca} outra={escolhida ? undefined : daMontagem} />
    </section>
  )
}

// A ficha. Com outra peça do mesmo tipo na montagem, as duas ficam lado a lado e o que muda aparece em negrito.
function Especificacoes({ peca, outra }) {
  const nomes = [...new Set([...peca.especificacoes, ...(outra?.especificacoes ?? [])].map(e => e.nome))]
  const linhas = [...nomes.map(n => [n, espec(peca, n), espec(outra, n)]), ...(outra ? [['Preço', brl(peca.preco), brl(outra.preco)]] : [])]
  return (
    <table className="ficha-tabela">
      <caption className={outra ? '' : 'so-leitor'}>{outra ? 'Compare com a da sua montagem' : 'Especificações'}</caption>
      {outra && <thead><tr><td /><th scope="col">{peca.nome}</th><th scope="col"><i className="pino" />{outra.nome}</th></tr></thead>}
      <tbody>
        {linhas.map(([nome, desta, daOutra]) => (
          <tr key={nome} className={outra && desta === daOutra ? 'igual' : ''}>
            <th scope="row">{nome}</th>
            <td>{desta ?? 'não usa'}</td>
            {outra && <td>{daOutra ?? 'não usa'}</td>}
          </tr>
        ))}
      </tbody>
    </table>
  )
}

// No celular a fileira de fotos não cabe: uma seta de cada lado da foto passa de peça em peça
function Vizinha({ opcao, irPara, tipo, rotulo, depois = false }) {
  if (!opcao) return null
  return (
    <Link className={`vizinha ${depois ? 'depois' : ''}`} to={irPara(tipo.id, opcao.peca.codigo)} replace aria-label={`${rotulo}: ${opcao.peca.nome}`}>
      <Seta />
    </Link>
  )
}

const Seta = () => <svg viewBox="0 0 16 16" aria-hidden="true"><path d="M10 3L5 8l5 5" /></svg>
