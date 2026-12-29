import { useState } from 'react'
import Barra from './componentes/Barra'
import Gabinete from './componentes/Gabinete'
import Lista from './componentes/Lista'
import { useBusca } from './hooks/useBusca'
import { CORES, useCorRgb } from './hooks/useCorRgb'
import { useSelecao } from './hooks/useSelecao'
import { proximoPasso, TIPOS } from './tipos'

export default function Montador() {
  const { selecao, query, escolher, mudarKits, limpar } = useSelecao()
  const [aberto, setAberto] = useState(() => TIPOS.find(t => !selecao[t.campo])?.id ?? null)
  const [pulados, setPulados] = useState([])
  const [cor, setCor] = useCorRgb()
  const montagem = useBusca(`/montagem?${query}`)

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

      <main className="bancada">
        <Gabinete montagem={montagem.dados} cor={cor} aberto={aberto} onAbrir={irPara} />
        <Lista montagem={montagem.dados} selecao={selecao} query={query} aberto={aberto}
          onAbrir={setAberto} onEscolher={escolher} onKits={mudarKits} onPular={pular} />
      </main>

      <Barra montagem={montagem.dados} pulados={pulados} onAbrir={irPara} />
    </>
  )
}
