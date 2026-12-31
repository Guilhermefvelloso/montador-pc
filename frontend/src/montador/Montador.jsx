import { useEffect, useRef, useState } from 'react'
import { Link, Outlet, useMatch, useNavigate } from 'react-router'
import { avisar } from '../componentes/recado'
import Topo from '../componentes/Topo'
import { LoginCancelado, useConta } from '../conta/conta'
import { avisoDeFora } from '../conta/avisoDeFora'
import PcMontado from './componentes/PcMontado'
import Resumo from './componentes/Resumo'
import Salvar from './componentes/Salvar'
import { useAdiantado } from './hooks/useAdiantado'
import { useBusca } from './hooks/useBusca'
import { useMontagemSalva } from './hooks/useMontagemSalva'
import { useSelecao } from './hooks/useSelecao'
import { estaLigado, proximoPasso, tipoPorId } from './tipos'

// Casca das telas do montador: guarda a montagem e mostra o resumo, que nunca sai da tela.
export default function Montador() {
  const { selecao, query, endereco, salvaId, escolher, mudarKits, abrir, marcarSalva } = useSelecao()
  const montagem = useBusca(`/montagem?${query}`)
  const [pulados, setPulados] = useState([])
  useAdiantado(montagem.dados && !montagem.atualizando && proximoPasso(montagem.dados, pulados)?.id, query)
  const [salvando, setSalvando] = useState(false)
  const [salva, setSalva] = useMontagemSalva(salvaId)
  const { comLogin } = useConta()
  const navigate = useNavigate()
  const noInicio = Boolean(useMatch('/montador'))

  // Peça que saiu do catálogo depois que a montagem foi salva; some quando a pessoa escolhe outra
  const fora = (salva?.foraDoCatalogo ?? []).filter(f => !selecao[tipoPorId(f.tipo).campo])

  // Todo link daqui de dentro leva a montagem junto
  const irPara = (tipo, codigo) => ({
    pathname: ['/montador', tipo && tipoPorId(tipo).slug, codigo].filter(Boolean).join('/'),
    search: endereco,
  })

  // A última peça que faltava leva de volta ao PC inteiro, que liga na frente da pessoa
  const estavaLigado = useRef(null)
  useEffect(() => {
    if (!montagem.dados) return
    const ligado = estaLigado(montagem.dados)
    if (ligado && estavaLigado.current === false && !noInicio) navigate({ pathname: '/montador', search: endereco })
    estavaLigado.current = ligado
  }, [montagem.dados, noInicio, endereco, navigate])

  function pular(tipo) {
    const novos = [...pulados, tipo]
    setPulados(novos)
    navigate(irPara(proximoPasso(montagem.dados, novos)?.id))
  }

  function recomecar() {
    const antes = { selecao, salvaId, pulados }
    abrir({ kits: 1 })
    setPulados([])
    if (!noInicio) navigate('/montador')
    avisar('Montagem nova, sem nenhuma peça.', 'Desfazer', () => {
      abrir(antes.selecao, antes.salvaId)
      setPulados(antes.pulados)
    })
  }

  async function pedirParaSalvar() {
    try {
      await comLogin(async () => {}, 'Entre para guardar esta montagem. As peças continuam aqui.')
      setSalvando(true)
    } catch (e) {
      if (!(e instanceof LoginCancelado)) avisar(e.message)
    }
  }

  function aoSalvar(nova) {
    setSalva(nova)
    marcarSalva(nova.id)
    setSalvando(false)
    avisar(`Montagem "${nova.nome}" salva.`, 'Ver minhas montagens', () => navigate('/minhas-montagens'))
  }

  return (
    <div className={`montador ${noInicio ? 'inteiro' : ''}`}>
      <Topo>
        {query && <CopiarLink query={query} />}
        {query && <button type="button" onClick={recomecar}>Recomeçar</button>}
      </Topo>

      <main id="conteudo" tabIndex={-1}>
        {montagem.erro ? <NaoAbriu erro={montagem.erro} onTentar={montagem.tentarDeNovo} onRecomecar={query ? recomecar : null} /> : (
          <>
            {fora.length > 0 && (
              <div className="faixa aviso" role="status">
                <p>{fora.map(avisoDeFora).join(' ')} Escolha outra peça no lugar.</p>
                <Link className="botao segundo pequeno" to={irPara(fora[0].tipo)}>Escolher outra</Link>
              </div>
            )}
            <Outlet context={{
              montagem: montagem.dados, selecao, query, pulados, escolher, mudarKits, pular, irPara,
            }} />
          </>
        )}
      </main>

      {!montagem.erro && (
        <Resumo montagem={montagem.dados} pulados={pulados} salva={salva} irPara={irPara} onSalvar={pedirParaSalvar} />
      )}
      {salvando && <Salvar salva={salva} selecao={selecao} onSalva={aoSalvar} onFechar={() => setSalvando(false)} />}
    </div>
  )
}

// Servidor desligado, ou um código de peça que não existe no endereço
function NaoAbriu({ erro, onTentar, onRecomecar }) {
  return (
    <div className="tela-vazia">
      <div className="tela-vazia-foto"><PcMontado /></div>
      <div role="alert">
        <h1>Não deu para abrir a montagem</h1>
        <p>{erro}</p>
        <p className="acoes">
          <button type="button" className="botao" onClick={onTentar}>Tentar de novo</button>
          {onRecomecar && <button type="button" className="link" onClick={onRecomecar}>Começar uma montagem nova</button>}
        </p>
      </div>
    </div>
  )
}

function CopiarLink({ query }) {
  async function copiar() {
    const link = `${window.location.origin}/montador?${query}`
    try {
      await navigator.clipboard.writeText(link)
      avisar('Link copiado. Quem abrir vê esta montagem.')
    } catch {
      avisar(`Copie o link daqui: ${link}`)
    }
  }
  return <button type="button" onClick={copiar}>Copiar link</button>
}
