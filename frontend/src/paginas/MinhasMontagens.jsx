import { useCallback, useEffect, useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router'
import { buscar, enviar } from '../api/http'
import Campo from '../componentes/Campo'
import Foto from '../componentes/Foto'
import { avisar } from '../componentes/recado'
import Rodape from '../componentes/Rodape'
import Topo from '../componentes/Topo'
import { useTitulo } from '../componentes/useTitulo'
import Vaga from '../componentes/Vaga'
import ApagarConta from '../conta/ApagarConta'
import { avisoDeFora } from '../conta/avisoDeFora'
import { LoginCancelado, useConta } from '../conta/conta'
import PcMontado from '../montador/componentes/PcMontado'
import { enderecoDe, selecaoDe } from '../montador/hooks/useSelecao'
import { luzesDe } from '../montador/luz'
import { brl, nomeComKits, pecaDe, TIPOS } from '../montador/tipos'
import { caminhoDoMontador } from '../montador/ultimaMontagem'

const data = new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' })

export default function MinhasMontagens() {
  useTitulo('Minhas montagens')
  const { conta } = useConta()
  if (conta === null) {
    return <Navigate to="/entrar" replace state={{ voltar: '/minhas-montagens', recado: 'Entre para ver as montagens que você salvou.' }} />
  }
  return (
    <>
      <Topo />
      <main id="conteudo" tabIndex={-1} className="pagina">
        <h1>Minhas montagens</h1>
        {conta ? <Lista conta={conta} /> : <Esperando />}
      </main>
      <Rodape />
    </>
  )
}

function Lista({ conta }) {
  const { comLogin } = useConta()
  const navigate = useNavigate()
  const [lista, setLista] = useState(null)
  const [erro, setErro] = useState(null)
  const [tentativa, setTentativa] = useState(0)
  const [apagandoConta, setApagandoConta] = useState(false)

  useEffect(() => {
    const controller = new AbortController()
    buscar('/montagens', controller.signal)
      .then(l => { setErro(null); setLista(l) })
      .catch(e => { if (e.name !== 'AbortError') setErro(e.message) })
    return () => controller.abort()
  }, [tentativa])

  // Toda ação passa por aqui: se a sessão venceu, pede o login e continua
  const fazer = useCallback(async acao => {
    setErro(null)
    try {
      return await comLogin(acao, 'Entre para ver as suas montagens.')
    } catch (e) {
      if (!(e instanceof LoginCancelado)) setErro(e.message)
      return undefined
    }
  }, [comLogin])

  async function renomear(id, nome) {
    const nova = await fazer(() => enviar('PATCH', `/montagens/${id}`, { nome }))
    if (!nova) return false
    setLista(l => l.map(m => (m.id === id ? nova : m)))
    avisar(`Agora ela se chama "${nova.nome}".`)
    return true
  }

  async function apagar(id, nome) {
    const feito = await fazer(() => enviar('DELETE', `/montagens/${id}`).then(() => true))
    if (!feito) return
    setLista(l => l.filter(m => m.id !== id))
    avisar(`Montagem "${nome}" apagada.`)
  }

  return (
    <>
      {erro && (
        <div className="faixa erro" role="alert">
          <p>{erro}</p>
          <button type="button" className="botao pequeno" onClick={() => setTentativa(t => t + 1)}>Tentar de novo</button>
        </div>
      )}
      {!lista && !erro && <Esperando />}
      {lista?.length === 0 && <Nenhuma />}
      {lista?.length > 0 && (
        <ul className="salvas">
          {lista.map(m => (
            <Salva key={m.id} salva={m} onRenomear={nome => renomear(m.id, nome)} onApagar={() => apagar(m.id, m.nome)} />
          ))}
        </ul>
      )}
      <section className="sua-conta" aria-labelledby="sua-conta">
        <h2 id="sua-conta">Sua conta</h2>
        <p>{conta.nome}, {conta.email}</p>
        <button type="button" className="link" onClick={() => setApagandoConta(true)}>Apagar minha conta</button>
      </section>
      {apagandoConta && (
        <ApagarConta onFechar={() => setApagandoConta(false)}
          onPronto={() => { avisar('Conta apagada, com todas as montagens.'); navigate('/') }} />
      )}
    </>
  )
}

const Esperando = () => (
  <div className="salvas esperando" role="status"><span className="so-leitor">Carregando montagens...</span><i /><i /></div>
)

function Nenhuma() {
  return (
    <div className="tela-vazia">
      <div className="tela-vazia-foto"><PcMontado /></div>
      <div>
        <h2>Nenhuma montagem salva</h2>
        <p>Escolha as peças no montador e use "Salvar montagem". Ela aparece aqui com o preço do dia.</p>
        <p className="acoes">
          <Link className="botao" to={caminhoDoMontador()}>Montar meu PC</Link>
          <Link className="link" to="/#prontas">Ver montagens prontas</Link>
        </p>
      </div>
    </div>
  )
}

function Salva({ salva, onRenomear, onApagar }) {
  const [modo, setModo] = useState(null) // "renomear" ou "apagar"
  const { id, nome, atualizadaEm, montagem, foraDoCatalogo } = salva
  const abrir = `/montador${enderecoDe(selecaoDe(montagem), id)}`

  async function renomear(e) {
    e.preventDefault()
    if (await onRenomear(new FormData(e.currentTarget).get('nome'))) setModo(null)
  }

  return (
    <li className="salva">
      <Link className="salva-pc" to={abrir} tabIndex={-1} aria-hidden="true"><PcMontado {...luzesDe(montagem)} quieto tamanhos="268px" /></Link>
      <div className="salva-dados">
        {modo === 'renomear' ? (
          <form onSubmit={renomear} noValidate>
            <Campo rotulo="Novo nome" name="nome" defaultValue={nome} maxLength={80} autoFocus />
            <button type="submit" className="botao pequeno">Salvar nome</button>
            <button type="button" className="link" onClick={() => setModo(null)}>Cancelar</button>
          </form>
        ) : <h2><Link to={abrir}>{nome}</Link></h2>}
        <p className="salva-data">{data.format(new Date(atualizadaEm))}</p>
        <p className="preco">{brl(montagem.total)}</p>
        <Situacao montagem={montagem} fora={foraDoCatalogo.length} />
        {foraDoCatalogo.map(f => <p key={f.tipo} className="salva-aviso">{avisoDeFora(f)}</p>)}
        {modo === 'apagar' ? (
          <div className="salva-acoes" role="alert">
            <p>Apagar "{nome}"? Não dá para desfazer.</p>
            <button type="button" className="botao perigo pequeno" onClick={onApagar}>Apagar</button>
            <button type="button" className="link" onClick={() => setModo(null)} autoFocus>Cancelar</button>
          </div>
        ) : modo === null && (
          <div className="salva-acoes">
            <Link className="botao pequeno" to={abrir} aria-label={`Abrir ${nome}`}>Abrir</Link>
            <button type="button" className="link" onClick={() => setModo('renomear')}>Renomear</button>
            <button type="button" className="link" onClick={() => setModo('apagar')}>Apagar</button>
          </div>
        )}
      </div>
      <ul className="salva-pecas">
        {TIPOS.map(t => {
          const peca = pecaDe(montagem, t.id)
          if (peca) return <li key={t.id}><Foto peca={peca} /><span>{nomeComKits(montagem, peca)}</span></li>
          return montagem.faltando.includes(t.id) && <li key={t.id} className="falta"><Vaga tipo={t.id} /><span>{t.nome}</span></li>
        })}
      </ul>
    </li>
  )
}

function Situacao({ montagem: { completa, faltando, situacao }, fora }) {
  if (fora > 0) return null
  if (situacao === 'INCOMPATIVEL') return <p className="salva-aviso erro">Tem peças que não encaixam</p>
  if (!completa) return <p className="salva-situacao">{faltando.length === 1 ? 'Falta 1 peça' : `Faltam ${faltando.length} peças`}</p>
  if (situacao === 'COM_AVISOS') return <p className="salva-aviso">Completa, com um aviso</p>
  return <p className="salva-situacao ok">Completa, tudo encaixa</p>
}
