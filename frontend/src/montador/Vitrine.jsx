import { useState } from 'react'
import { Link, useParams } from 'react-router'
import Foto, { fotoDe } from '../componentes/Foto'
import { useTitulo } from '../componentes/useTitulo'
import { ConteudoNaoEncontrado } from '../paginas/NaoEncontrada'
import BotaoDeEscolher from './componentes/BotaoDeEscolher'
import Encaixe from './componentes/Encaixe'
import Kits from './componentes/Kits'
import PalcoLateral from './componentes/PalcoLateral'
import { useMontador } from './contexto'
import { useBusca } from './hooks/useBusca'
import { brl, emOrdem, espec, motivoOpcional, naoServe, nomeNaFrase, pedidoDaMontagem, tipoPorSlug } from './tipos'
import { voar } from './voo'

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
  const [escondidas, setEscondidas] = useState(false)

  const escolhida = selecao[tipo.campo]
  const marcas = [...new Set((dados ?? []).map(o => o.peca.marca))].sort((a, b) => a.localeCompare(b, 'pt-BR'))
  const daMarca = emOrdem(dados ?? [], ordem).filter(o => !marca || o.peca.marca === marca)
  const servem = daMarca.filter(o => !naoServe(o))
  const naoServem = daMarca.filter(naoServe)
  const opcional = motivoOpcional(montagem, tipo.id)
  const pedido = pedidoDaMontagem(montagem, tipo.id)
  const temOutras = montagem?.pecas.some(p => p.tipo !== tipo.id) ?? false

  const linha = (o, i) => (
    <Linha key={o.peca.codigo} opcao={o} tipo={tipo} prioridade={i < 6}
      escolhida={o.peca.codigo === escolhida} para={irPara(tipo.id, o.peca.codigo)}
      kits={tipo.id === 'MEMORIA' && o.peca.codigo === escolhida && <Kits kits={selecao.kits} onKits={mudarKits} />}
      onEscolher={e => {
        if (o.peca.codigo === escolhida) return escolher(tipo.campo, undefined)
        voar(e.currentTarget.closest('.peca').querySelector('.foto'), tipo.id)
        escolher(tipo.campo, o.peca.codigo)
      }} />
  )

  return (
    <section className="vitrine" aria-labelledby="vitrine-titulo">
      <div className="vitrine-topo">
        <h1 id="vitrine-titulo">{tipo.nome}</h1>
        <p>{tipo.texto}{pedido && <strong> {pedido}</strong>}</p>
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
            <>
              <div className="marcas" role="group" aria-label="Marca">
                {[null, ...marcas].map(m => (
                  <button key={m ?? 'todas'} type="button" aria-pressed={marca === m} onClick={() => setMarca(m)}>{m ?? 'Todas'}</button>
                ))}
              </div>
              <Escolha rotulo="Marca" className="marcas-no-celular" valor={marca ?? ''} onMudar={m => setMarca(m || null)}
                opcoes={[['', 'Todas'], ...marcas.map(m => [m, m])]} />
            </>
          )}
          <Escolha rotulo="Ordem" valor={ordem} onMudar={setOrdem} opcoes={[['menor', 'Menor preço'], ['maior', 'Maior preço']]} />
        </div>
      )}

      {erro && (
        <div className="faixa erro" role="alert">
          <p>{erro}</p>
          <button type="button" className="botao pequeno" onClick={tentarDeNovo}>Tentar de novo</button>
        </div>
      )}
      {!dados && !erro && <Esperando nome={nomeNaFrase(tipo)} />}

      {dados && (
        <div className="tabela" style={{ '--fatos': tipo.fatos.length }} aria-busy={atualizando}>
          <div className="tabela-cabeca" aria-hidden="true">
            {tipo.fatos.map(f => <span key={f}>{f}</span>)}
            <span>Preço</span>
          </div>
          {temOutras && servem.length > 0 && <h2 className="grupo encaixam">{servem.length === 1 ? 'Encaixa' : 'Encaixam'} na sua montagem</h2>}
          {servem.length > 0 ? <ul className="pecas">{servem.map(linha)}</ul> : (
            <div className="sem-nada">
              <p>{marca ? `Nenhuma peça da ${marca} encaixa nesta montagem.` : 'Nenhuma peça daqui encaixa nesta montagem.'}</p>
              {marca && <button type="button" className="botao segundo pequeno" onClick={() => setMarca(null)}>Ver as outras marcas</button>}
            </div>
          )}
          {naoServem.length > 0 && (
            <>
              <h2 className="grupo">
                {naoServem.length === 1 ? 'Esta não encaixa' : `Estas ${naoServem.length} não encaixam`}
                <button type="button" className="link" aria-expanded={!escondidas} onClick={() => setEscondidas(e => !e)}>{escondidas ? 'Mostrar' : 'Esconder'}</button>
              </h2>
              <ul className="pecas">{naoServem.filter(o => !escondidas || o.peca.codigo === escolhida).map(linha)}</ul>
            </>
          )}
        </div>
      )}
      {dados && <p className="vitrine-nota">Catálogo de demonstração, com algumas peças de cada tipo e preços ilustrativos.</p>}
    </section>
  )
}

function Escolha({ rotulo, className = '', valor, onMudar, opcoes }) {
  return (
    <label className={`ordem ${className}`}>
      {rotulo}
      <select value={valor} onChange={e => onMudar(e.target.value)}>
        {opcoes.map(([v, texto]) => <option key={v} value={v}>{texto}</option>)}
      </select>
    </label>
  )
}

// Uma peça por linha, com cada dado sempre na mesma coluna: dá para comparar correndo o olho de cima a baixo
function Linha({ opcao, tipo, prioridade, escolhida, para, kits, onEscolher }) {
  const { peca, situacao } = opcao
  return (
    <li className={`peca ${naoServe(opcao) ? 'nao-serve' : ''} ${escolhida ? 'escolhida' : ''}`}>
      <Link className="peca-foto" to={para} tabIndex={-1} aria-hidden="true"><Foto peca={peca} prioridade={prioridade} /></Link>
      <div className="peca-nome">
        {escolhida && <p className="na-montagem"><i className="pino" />Na sua montagem</p>}
        <p className="marca-da-peca">{peca.marca}</p>
        <h3><Link to={para}>{peca.nome}</Link></h3>
        {!fotoDe(peca.codigo) && <small>Imagem ilustrativa</small>}
      </div>
      <dl className="peca-fatos">
        {tipo.fatos.map(f => (
          <div key={f}><dt>{f}</dt><dd>{espec(peca, f) ?? <span className="nao-tem">não usa</span>}</dd></div>
        ))}
      </dl>
      <div className="peca-escolha">
        <strong className="preco">{brl(peca.preco)}</strong>
        <BotaoDeEscolher peca={peca} escolhida={escolhida} contra={naoServe(opcao)} onClick={onEscolher} />
        {kits}
      </div>
      {situacao !== 'COMPATIVEL' && <Encaixe opcao={opcao} />}
    </li>
  )
}

// O lugar das peças já aparece do tamanho certo, para a tela não pular
function Esperando({ nome }) {
  return (
    <div className="tabela esperando" role="status">
      <span className="so-leitor">Carregando {nome}...</span>
      {[1, 2, 3, 4, 5].map(n => <i key={n} />)}
    </div>
  )
}
