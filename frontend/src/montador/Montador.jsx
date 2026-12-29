import { useState } from 'react'
import { LoginCancelado, useConta } from '../conta/conta'
import JanelaDaConta from '../conta/JanelaDaConta'
import MinhasMontagens, { avisoDeFora } from '../conta/MinhasMontagens'
import Barra from './componentes/Barra'
import Gabinete from './componentes/Gabinete'
import Lista from './componentes/Lista'
import Salvar from './componentes/Salvar'
import { useBusca } from './hooks/useBusca'
import { CORES, useCorRgb } from './hooks/useCorRgb'
import { useMontagemSalva } from './hooks/useMontagemSalva'
import { useSelecao } from './hooks/useSelecao'
import { proximoPasso, tipoPorId, TIPOS } from './tipos'

export default function Montador() {
  const { selecao, query, salvaId, escolher, mudarKits, limpar, abrir, marcarSalva } = useSelecao()
  const [aberto, setAberto] = useState(() => TIPOS.find(t => !selecao[t.campo])?.id ?? null)
  const [pulados, setPulados] = useState([])
  const [cor, setCor] = useCorRgb()
  const montagem = useBusca(`/montagem?${query}`)

  const { conta, sair, comLogin } = useConta()
  const [janela, setJanela] = useState(null) // "entrar", "criar", "montagens" ou "salvar"
  const [recado, setRecado] = useState(null)
  const [salva, setSalva] = useMontagemSalva(salvaId)
  // Peça que saiu do catálogo depois que a montagem foi salva; some quando a pessoa escolhe outra
  const fora = (salva?.foraDoCatalogo ?? []).filter(f => !selecao[tipoPorId(f.tipo).campo])

  // Vindo do desenho ou da barra, a lista rola até o tipo pedido
  function irPara(tipo) {
    setAberto(tipo)
    requestAnimationFrame(() => {
      document.getElementById(`tipo-${tipo}`)?.scrollIntoView({ block: 'start' })
    })
  }

  function pular(tipo) {
    const novos = [...pulados, tipo]
    setPulados(novos)
    const proximo = proximoPasso(montagem.dados, novos)
    if (proximo) irPara(proximo.id)
    else setAberto(null)
  }

  function recomecar() {
    limpar()
    setPulados([])
    setAberto(TIPOS[0].id)
  }

  function avisar(texto) {
    setRecado(texto)
    setTimeout(() => setRecado(atual => (atual === texto ? null : atual)), 6000)
  }

  async function pedirParaSalvar() {
    try {
      await comLogin(async () => {}, 'Entre para guardar esta montagem. As peças continuam aqui.')
      setJanela('salvar')
    } catch (e) {
      if (!(e instanceof LoginCancelado)) avisar(e.message)
    }
  }

  function aoSalvar(nova) {
    setSalva(nova)
    marcarSalva(nova.id)
    setJanela(null)
    avisar(`"${nova.nome}" está em Minhas montagens.`)
  }

  function abrirSalva(m) {
    const pecas = { kits: m.montagem.kitsDeMemoria }
    for (const p of m.montagem.pecas) pecas[tipoPorId(p.tipo).campo] = p.codigo
    setSalva(m)
    abrir(pecas, m.id)
    setPulados([])
    setAberto(TIPOS.find(t => !pecas[t.campo])?.id ?? null)
    setJanela(null)
  }

  // Renomeada ou apagada em "Minhas montagens" enquanto estava aberta aqui
  function aoMudarSalva(m) {
    if (m.id !== salvaId) return
    if (m.apagada) marcarSalva(null)
    else setSalva(m)
  }

  return (
    <>
      <header className="cabecalho">
        <h1>Montador de PC</h1>
        <fieldset className="cores">
          <legend>Cor</legend>
          {CORES.map(c => (
            <label key={c.valor} style={{ '--cor': c.valor }} title={c.nome}>
              <input type="radio" name="cor" checked={cor === c.valor} onChange={() => setCor(c.valor)} />
              <span className="so-leitor">{c.nome}</span>
            </label>
          ))}
        </fieldset>
        <button type="button" className="botao-texto" onClick={recomecar} disabled={!query}>
          Recomeçar
        </button>
        <nav className="menu-da-conta" aria-label="Conta">
          {conta === null && (
            <>
              <button type="button" className="botao-texto" onClick={() => setJanela('entrar')}>Entrar</button>
              <button type="button" className="botao contorno-botao" onClick={() => setJanela('criar')}>Criar conta</button>
            </>
          )}
          {conta && (
            <>
              <span className="menu-nome">{conta.nome}</span>
              <button type="button" className="botao-texto" onClick={() => setJanela('montagens')}>Minhas montagens</button>
              <button type="button" className="botao-texto" onClick={() => sair().catch(e => avisar(e.message))}>Sair</button>
            </>
          )}
        </nav>
      </header>

      {montagem.erro && (
        <div className="falha" role="alert">
          <p>{montagem.erro}</p>
          <button type="button" className="botao" onClick={montagem.tentarDeNovo}>Tentar de novo</button>
          {query && (
            <button type="button" className="botao-texto" onClick={recomecar}>Começar uma montagem nova</button>
          )}
        </div>
      )}
      {!montagem.erro && fora.length > 0 && (
        <div className="falha" role="status">
          <p>{fora.map(avisoDeFora).join(' ')} Escolha outra no lugar.</p>
          <button type="button" className="botao" onClick={() => irPara(fora[0].tipo)}>Escolher outra</button>
        </div>
      )}
      <p className="recado-flutuante" role="status">{recado}</p>

      <main className="bancada">
        <Gabinete montagem={montagem.dados} cor={cor} aberto={aberto} onAbrir={irPara} />
        <Lista montagem={montagem.dados} selecao={selecao} query={query} aberto={aberto}
          onAbrir={setAberto} onEscolher={escolher} onKits={mudarKits} onPular={pular} />
      </main>

      <Barra montagem={montagem.dados} pulados={pulados} query={query} salva={salva} onAbrir={irPara} onSalvar={pedirParaSalvar} />

      {(janela === 'entrar' || janela === 'criar') && (
        <JanelaDaConta key={janela} criar={janela === 'criar'} onPronto={() => setJanela(null)} onFechar={() => setJanela(null)} />
      )}
      {janela === 'salvar' && <Salvar salva={salva} selecao={selecao} onSalva={aoSalvar} onFechar={() => setJanela(null)} />}
      {janela === 'montagens' && (
        <MinhasMontagens onAbrir={abrirSalva} onFechar={() => setJanela(null)}
          onMudou={aoMudarSalva} />
      )}
    </>
  )
}
