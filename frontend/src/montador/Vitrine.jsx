import { useState } from 'react'
import { Link, useParams } from 'react-router'
import Foto, { fotoDe } from '../componentes/Foto'
import { useTitulo } from '../componentes/useTitulo'
import { ConteudoNaoEncontrado } from '../paginas/NaoEncontrada'
import Encaixe from './componentes/Encaixe'
import Kits from './componentes/Kits'
import PalcoLateral from './componentes/PalcoLateral'
import { useMontador } from './contexto'
import { useBusca } from './hooks/useBusca'
import { brl, espec, motivoOpcional, nomeNaFrase, tipoPorSlug } from './tipos'

const naoServe = o => o.situacao === 'INCOMPATIVEL'

export default function Vitrine() {
  const { tipo: slug } = useParams()
  const tipo = tipoPorSlug(slug)
  if (!tipo) return <ConteudoNaoEncontrado />
  return (
    <div className="com-lateral">
      <PalcoLateral tipo={tipo} />
      <Opcoes key={tipo.id} tipo={tipo} />
    </div>
  )
}

function Opcoes({ tipo }) {
  useTitulo(tipo.nome)
  const { montagem, selecao, query, escolher, mudarKits, pular, irPara } = useMontador()
  const { dados, erro, atualizando, tentarDeNovo } = useBusca(`/montagem/opcoes/${tipo.id}?${query}`)
  const [marca, setMarca] = useState(null)
  const [ordem, setOrdem] = useState('menor')
  const [soQueServem, setSoQueServem] = useState(false)

  const opcoes = dados ?? []
  const escolhida = selecao[tipo.campo]
  const marcas = [...new Set(opcoes.map(o => o.peca.marca))].sort((a, b) => a.localeCompare(b, 'pt-BR'))
  const fora = opcoes.filter(naoServe).length
  const visiveis = opcoes
    .filter(o => !marca || o.peca.marca === marca)
    .filter(o => !soQueServem || !naoServe(o) || o.peca.codigo === escolhida)
    // quem não encaixa vai para o fim; dentro de cada grupo, pelo preço
    .sort((a, b) => naoServe(a) - naoServe(b) || (a.peca.preco - b.peca.preco) * (ordem === 'menor' ? 1 : -1))
  const opcional = motivoOpcional(montagem, tipo.id)
  const temOutras = montagem?.pecas.some(p => p.tipo !== tipo.id) ?? false

  return (
    <section className="vitrine" aria-labelledby="vitrine-titulo">
      <div className="vitrine-topo">
        <h1 id="vitrine-titulo">{tipo.nome}</h1>
        <p>{tipo.texto}</p>
      </div>

      {opcional && (
        <div className="opcional">
          <p>{opcional}</p>
          <button type="button" className="botao segundo pequeno" onClick={() => pular(tipo.id)}>Pular</button>
        </div>
      )}

      {dados && (
        <div className="filtros">
          {marcas.length > 1 && (
            <div className="marcas" role="group" aria-label="Marca">
              {[null, ...marcas].map(m => (
                <button key={m ?? 'todas'} type="button" aria-pressed={marca === m} onClick={() => setMarca(m)}>{m ?? 'Todas'}</button>
              ))}
            </div>
          )}
          <label className="ordem">
            Ordem
            <select value={ordem} onChange={e => setOrdem(e.target.value)}>
              <option value="menor">Menor preço</option>
              <option value="maior">Maior preço</option>
            </select>
          </label>
          {fora > 0 && (
            <label className="caixa">
              <input type="checkbox" checked={soQueServem} onChange={e => setSoQueServem(e.target.checked)} />
              {fora === 1 ? 'Esconder a que não encaixa' : `Esconder as ${fora} que não encaixam`}
            </label>
          )}
        </div>
      )}

      {erro && (
        <div className="faixa erro" role="alert">
          <p>{erro}</p>
          <button type="button" className="botao pequeno" onClick={tentarDeNovo}>Tentar de novo</button>
        </div>
      )}
      {!dados && !erro && <Esperando nome={nomeNaFrase(tipo)} />}
      {dados && visiveis.length === 0 && (
        <div className="sem-nada">
          <p>{marca ? `Nenhuma peça da ${marca} encaixa nesta montagem.` : 'Nenhuma peça daqui encaixa nesta montagem.'}</p>
          <button type="button" className="botao segundo" onClick={() => { setMarca(null); setSoQueServem(false) }}>Mostrar todas</button>
        </div>
      )}
      <ul className="pecas" aria-busy={atualizando}>
        {visiveis.map((o, i) => (
          <Cartao key={o.peca.codigo} opcao={o} tipo={tipo} temOutras={temOutras} prioridade={i < 4}
            escolhida={o.peca.codigo === escolhida} para={irPara(tipo.id, o.peca.codigo)}
            kits={tipo.id === 'MEMORIA' && o.peca.codigo === escolhida && <Kits kits={selecao.kits} onKits={mudarKits} />}
            onEscolher={() => escolher(tipo.campo, o.peca.codigo === escolhida ? undefined : o.peca.codigo)} />
        ))}
      </ul>
      {dados && <p className="vitrine-nota">Catálogo de demonstração, com algumas peças de cada tipo e preços ilustrativos.</p>}
    </section>
  )
}

function Cartao({ opcao, tipo, temOutras, prioridade, escolhida, para, kits, onEscolher }) {
  const { peca } = opcao
  return (
    <li className={`cartao ${naoServe(opcao) ? 'nao-serve' : ''} ${escolhida ? 'escolhida' : ''}`}>
      <Link className="cartao-foto" to={para} tabIndex={-1} aria-hidden="true">
        <Foto peca={peca} prioridade={prioridade} />
        {escolhida && <span className="na-montagem"><i className="pino" />Na sua montagem</span>}
      </Link>
      <div className="cartao-dados">
        <p className="marca-da-peca">{peca.marca}{!fotoDe(peca.codigo) && <small>Imagem ilustrativa</small>}</p>
        <h2><Link to={para}>{peca.nome}</Link></h2>
        <dl className="fatos">
          {tipo.fatos.filter(f => espec(peca, f)).map(f => (
            <div key={f}><dt>{f}</dt><dd>{espec(peca, f)}</dd></div>
          ))}
        </dl>
        <Encaixe opcao={opcao} temOutras={temOutras && !escolhida} />
      </div>
      <div className="cartao-pe">
        <strong className="preco">{brl(peca.preco)}</strong>
        {kits}
        <BotaoDeEscolher peca={peca} escolhida={escolhida} naoServe={naoServe(opcao)} onClick={onEscolher} />
      </div>
    </li>
  )
}

export function BotaoDeEscolher({ peca, escolhida, naoServe: contra, onClick }) {
  const texto = escolhida ? 'Remover' : contra ? 'Escolher mesmo assim' : 'Escolher'
  return (
    <button type="button" className={`botao ${escolhida || contra ? 'segundo' : ''}`} onClick={onClick}
      aria-label={`${texto}: ${peca.marca} ${peca.nome}`}>
      {texto}
    </button>
  )
}

// O lugar das peças já aparece do tamanho certo, para a tela não pular
function Esperando({ nome }) {
  return (
    <div className="pecas esperando" role="status">
      <span className="so-leitor">Carregando {nome}...</span>
      {[1, 2, 3, 4].map(n => <i key={n} />)}
    </div>
  )
}
