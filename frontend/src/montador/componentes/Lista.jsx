import { useState } from 'react'
import { useBusca } from '../hooks/useBusca'
import { brl, estadoDaPeca, motivoOpcional, TEXTO_DO_ESTADO, textoVazio, TIPOS } from '../tipos'
import Creditos from './Creditos'
import Detalhe from './Detalhe'
import Foto, { temFotoReal } from './Foto'

// Uma linha por tipo de peça; a linha aberta mostra as opções do catálogo.
export default function Lista({ montagem, selecao, query, aberto, onAbrir, onEscolher, onKits, onPular }) {
  const [verCreditos, setVerCreditos] = useState(false)
  return (
    <section className="lista" aria-label="Peças">
      {TIPOS.map(tipo => {
        const peca = montagem?.pecas.find(p => p.tipo === tipo.id)
        const estado = estadoDaPeca(montagem, tipo.id)
        const estaAberto = aberto === tipo.id
        const kits = tipo.id === 'MEMORIA' ? montagem?.kitsDeMemoria ?? 1 : 1
        return (
          <div key={tipo.id} id={`tipo-${tipo.id}`} className={`tipo ${estado} ${estaAberto ? 'aberto' : ''}`}>
            <h2>
              <button type="button" className="tipo-topo" aria-expanded={estaAberto}
                onClick={() => onAbrir(estaAberto ? null : tipo.id)}>
                <Foto key={peca?.codigo} tipo={tipo.id} peca={peca} />
                <span className="tipo-nome">
                  <small>{tipo.nome}</small>
                  <strong>{peca ? `${kits > 1 ? `${kits} x ` : ''}${peca.nome}` : textoVazio(montagem, tipo.id)}</strong>
                </span>
                {peca && <span className="tipo-preco">{brl(peca.preco * kits)}</span>}
                <span className="led" aria-hidden="true" />
                <span className="so-leitor">{TEXTO_DO_ESTADO[estado]}</span>
              </button>
            </h2>
            {estaAberto && (
              <Opcoes tipo={tipo} escolhida={selecao[tipo.campo]} kits={selecao.kits} query={query}
                opcional={motivoOpcional(montagem, tipo.id)} onPular={() => onPular(tipo.id)}
                onEscolher={onEscolher} onKits={onKits} />
            )}
          </div>
        )
      })}
      <button type="button" className="botao-texto" onClick={() => setVerCreditos(true)}>Créditos das fotos</button>
      {verCreditos && <Creditos onFechar={() => setVerCreditos(false)} />}
    </section>
  )
}

function Opcoes({ tipo, escolhida, kits, query, opcional, onPular, onEscolher, onKits }) {
  const { dados, erro, atualizando, tentarDeNovo } = useBusca(`/montagem/opcoes/${tipo.id}?${query}`)
  const [soQueServem, setSoQueServem] = useState(false)
  const [ampliada, setAmpliada] = useState(null)

  const opcoes = dados ?? []
  const fora = opcoes.filter(o => o.situacao === 'INCOMPATIVEL').length
  const visiveis = soQueServem
    ? opcoes.filter(o => o.situacao !== 'INCOMPATIVEL' || o.peca.codigo === escolhida)
    : opcoes
  const emDetalhe = opcoes.find(o => o.peca.codigo === ampliada)
  const alternar = codigo => onEscolher(tipo.campo, codigo === escolhida ? undefined : codigo)

  return (
    <div className="opcoes">
      {opcional && (
        <div className="opcional">
          <p>{opcional}</p>
          <button type="button" className="botao contorno-botao" onClick={onPular}>Pular</button>
        </div>
      )}
      {fora > 0 && (
        <label className="filtro">
          <input type="checkbox" checked={soQueServem} onChange={e => setSoQueServem(e.target.checked)} />
          {fora === 1 ? 'Esconder a que não serve' : `Esconder as ${fora} que não servem`}
        </label>
      )}
      {tipo.id === 'MEMORIA' && escolhida && <Kits kits={kits} onKits={onKits} />}
      {erro && (
        <div className="falha" role="alert">
          <p>{erro}</p>
          <button type="button" className="botao" onClick={tentarDeNovo}>Tentar de novo</button>
        </div>
      )}
      {!dados && !erro && <p className="recado">Carregando peças...</p>}
      {dados && visiveis.length === 0 && (
        <p className="recado">Nenhuma peça daqui serve nesta montagem. Troque uma das outras peças.</p>
      )}
      <ul className="vitrine" aria-busy={atualizando}>
        {visiveis.map(o => (
          <Cartao key={o.peca.codigo} opcao={o} escolhida={o.peca.codigo === escolhida}
            onAmpliar={() => setAmpliada(o.peca.codigo)} onEscolher={() => alternar(o.peca.codigo)} />
        ))}
      </ul>
      {emDetalhe && (
        <Detalhe opcao={emDetalhe} escolhida={ampliada === escolhida}
          onEscolher={() => alternar(ampliada)} onFechar={() => setAmpliada(null)} />
      )}
    </div>
  )
}

function Cartao({ opcao: { peca, situacao, problemas }, escolhida, onAmpliar, onEscolher }) {
  return (
    <li className={`cartao ${situacao} ${escolhida ? 'escolhido' : ''}`}>
      <button type="button" className="cartao-foto" onClick={onAmpliar} aria-label={`Ver detalhes: ${peca.marca} ${peca.nome}`}>
        <Foto tipo={peca.tipo} peca={peca} />
        {!temFotoReal(peca.codigo) && <span className="ilustrativa">Imagem ilustrativa</span>}
      </button>
      <div className="cartao-dados">
        <small>{peca.marca}</small>
        <h3>{peca.nome}</h3>
        <p className="cartao-especs">{peca.especificacoes.slice(0, 3).map(e => e.valor).join(', ')}</p>
        {problemas.map(p => <p key={p.titulo} className={`aviso-peca ${p.nivel}`}>{p.mensagem}</p>)}
      </div>
      <div className="cartao-pe">
        <strong>{brl(peca.preco)}</strong>
        <button type="button" className={escolhida ? 'botao contorno-botao' : 'botao'} aria-pressed={escolhida}
          aria-label={`${escolhida ? 'Remover' : 'Escolher'} ${peca.marca} ${peca.nome}`} onClick={onEscolher}>
          {escolhida ? 'Remover' : 'Escolher'}
        </button>
      </div>
    </li>
  )
}

function Kits({ kits, onKits }) {
  return (
    <div className="kits">
      <span id="kits-rotulo">Quantidade de kits</span>
      <div role="group" aria-labelledby="kits-rotulo">
        <button type="button" aria-label="Menos um kit" disabled={kits <= 1} onClick={() => onKits(kits - 1)}>−</button>
        <output>{kits}</output>
        <button type="button" aria-label="Mais um kit" disabled={kits >= 4} onClick={() => onKits(kits + 1)}>+</button>
      </div>
    </div>
  )
}
