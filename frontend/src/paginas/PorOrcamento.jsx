import { useEffect, useRef, useState } from 'react'
import { Link, useLocation, useSearchParams } from 'react-router'
import Contado from '../componentes/Contado'
import Credito from '../componentes/Credito'
import Foto from '../componentes/Foto'
import Rodape from '../componentes/Rodape'
import Topo from '../componentes/Topo'
import { useTitulo } from '../componentes/useTitulo'
import PcMontado from '../montador/componentes/PcMontado'
import { useBusca } from '../montador/hooks/useBusca'
import { enderecoDe, selecaoDe } from '../montador/hooks/useSelecao'
import { brl, espec, pecaDe, tipoPorId } from '../montador/tipos'
import FormularioDoOrcamento from '../orcamento/FormularioDoOrcamento'
import Recibo from '../orcamento/Recibo'
import { enderecoDoOrcamento, milhar, USOS, usoPorId, usoPorSlug } from '../orcamento/usos'

// O pedido mora no endereço: recarregar, voltar ou mandar o link mostra a mesma sugestão.
export default function PorOrcamento() {
  useTitulo('PC por orçamento')
  const [params] = useSearchParams()
  const uso = usoPorSlug(params.get('uso'))
  const orcamento = /^[1-9]\d{0,5}$/.test(params.get('orcamento') ?? '') ? params.get('orcamento') : undefined
  const [marcado, setMarcado] = useState(uso ?? USOS[0])

  return (
    <>
      <div className="por-orcamento">
        <Topo />
        <main id="conteudo" tabIndex={-1}>
          <section className="pergunta">
            <div>
              <h1>Quanto você quer gastar?</h1>
              <FormularioDoOrcamento orcamento={orcamento} uso={uso} aoVivo={Boolean(orcamento && uso)} onUso={setMarcado} />
              <p className="pergunta-nota">O valor é só do PC. Monitor, teclado, mouse e Windows ficam de fora.</p>
            </div>
          </section>
          {orcamento && uso ? <Resposta orcamento={orcamento} uso={uso} /> : <PalcoApagado uso={marcado} />}
        </main>
      </div>
      <Rodape />
    </>
  )
}

// Sem montagem para mostrar, o PC acende só no que pesa mais para o uso marcado
function PalcoApagado({ uso, children }) {
  return (
    <section className="resposta-palco no-preto" aria-live="polite">
      <div className="resposta-foto"><PcMontado acesas={(uso?.pesam ?? []).map(tipo => ({ tipo, codigo: 'uso' }))} tamanhos="(max-width: 1100px) 100vw, 1200px" /></div>
      <div className="resposta-texto">
        {children ?? <><h2>{uso.regra}</h2><p>Diga o valor, e a montagem aparece aqui.</p></>}
      </div>
      <p className="palco-credito"><Credito nome="pc-montado" /></p>
    </section>
  )
}

function Resposta({ orcamento, uso }) {
  const { state } = useLocation()
  const { dados, erro, atualizando, tentarDeNovo } = useBusca(`/montagem/sugestao?orcamento=${orcamento}&uso=${uso.id}`)
  const titulo = useRef(null)

  // Quem acabou de pedir vai direto para a resposta. No celular ela fica abaixo do formulário.
  useEffect(() => {
    if (atualizando || !state?.mostrar) return
    titulo.current?.focus({ preventScroll: true })
    titulo.current?.scrollIntoView({ block: 'nearest' })
  }, [atualizando, state])

  if (erro) {
    return (
      <PalcoApagado>
        <div role="alert">
          <h2>A sugestão não chegou</h2>
          <p>{erro}</p>
        </div>
        <button type="button" className="botao" onClick={tentarDeNovo}>Tentar de novo</button>
      </PalcoApagado>
    )
  }
  if (!dados) return <PalcoApagado uso={uso}><h2>{uso.regra}</h2><p role="status">Escolhendo as peças...</p></PalcoApagado>
  const daResposta = { sugestao: dados, uso: usoPorId(dados.uso), titulo }
  return dados.montagem ? <Sugestao {...daResposta} atualizando={atualizando} /> : <SemDinheiro {...daResposta} />
}

function SemDinheiro({ sugestao: { orcamento, valorMinimo }, uso, titulo }) {
  const bastante = Math.ceil(valorMinimo)
  return (
    <PalcoApagado>
      <h2 ref={titulo} tabIndex={-1}>R$ {milhar(orcamento)} não dá para um PC completo</h2>
      <p>Para {uso.nome.toLowerCase()}, o PC mais barato que dá para montar com este catálogo custa {brl(valorMinimo)}.</p>
      <Link className="botao" to={enderecoDoOrcamento(bastante, uso)} state={{ mostrar: true }}>Ver a montagem de R$ {milhar(bastante)}</Link>
    </PalcoApagado>
  )
}

function Sugestao({ sugestao: { montagem, orcamento, sobra, motivo, noMaximo }, uso, titulo, atualizando }) {
  const principal = pecaDe(montagem, 'PLACA_DE_VIDEO') ?? pecaDe(montagem, 'PROCESSADOR')
  return (
    <>
      <section className="resposta" aria-busy={atualizando}>
        <h2 ref={titulo} tabIndex={-1}>Um PC para {uso.nome.toLowerCase()}</h2>
        <p className="resposta-motivo">{motivo}{noMaximo && ' Mesmo com mais dinheiro, a sugestão seria esta.'}</p>
        {montagem.problemas.map(p => <p key={p.titulo} className="faixa aviso"><strong>{p.titulo}.</strong> {p.mensagem}</p>)}
        <div className="escolhidas">
          <Principal peca={principal} />
          <Recibo montagem={montagem} orcamento={orcamento} sobra={sobra} />
        </div>
      </section>
      <footer className="resumo" aria-label="Resumo da sugestão">
        <div className="resumo-total">
          <strong className="preco"><Contado valor={montagem.total} formato={brl} /></strong>
          <small>Preços ilustrativos</small>
        </div>
        <p className="veredito">
          <strong>{sobra > 0 ? `Sobram ${brl(sobra)}` : 'Usa o valor inteiro'}</strong>
          <small>de R$ {milhar(orcamento)}</small>
        </p>
        <div className="resumo-acoes">
          <Link className="botao grande" to={`/montador${enderecoDe(selecaoDe(montagem))}`}>Abrir no montador</Link>
        </div>
      </footer>
    </>
  )
}

// A peça que mais pesou na escolha, de perto. O preço dela está no recibo.
function Principal({ peca }) {
  const tipo = tipoPorId(peca.tipo)
  return (
    <article className={`principal ${peca.tipo}`}>
      <Foto peca={peca} prioridade />
      <p className="principal-tipo">{tipo.nome}</p>
      <h3>{peca.nome}</h3>
      <dl className="fatos">
        {tipo.fatos.filter(f => espec(peca, f)).map(f => <div key={f}><dt>{f}</dt><dd>{espec(peca, f)}</dd></div>)}
      </dl>
    </article>
  )
}
