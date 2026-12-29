import { useCallback, useEffect, useState } from 'react'
import { buscar, enviar } from '../api/http'
import Campo from '../componentes/Campo'
import Janela from '../componentes/Janela'
import { brl, nomeNaFrase, tipoPorId } from '../montador/tipos'
import { LoginCancelado, useConta } from './conta'

const data = new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'long', year: 'numeric', hour: '2-digit', minute: '2-digit' })

export default function MinhasMontagens({ onAbrir, onMudou, onFechar }) {
  const { comLogin } = useConta()
  const [lista, setLista] = useState(null)
  const [erro, setErro] = useState(null)
  const [apagandoConta, setApagandoConta] = useState(false)

  // Toda ação passa por aqui: se a sessão venceu, pede o login e continua
  const fazer = useCallback(async acao => {
    setErro(null)
    try {
      return await comLogin(acao, 'Entre para ver as suas montagens.')
    } catch (e) {
      if (e instanceof LoginCancelado) onFechar()
      else setErro(e.message)
      return undefined
    }
  }, [comLogin, onFechar])

  useEffect(() => {
    let valendo = true
    buscar('/montagens').then(l => valendo && setLista(l), e => valendo && setErro(e.message))
    return () => { valendo = false }
  }, [])

  async function renomear(id, nome) {
    const nova = await fazer(() => enviar('PATCH', `/montagens/${id}`, { nome }))
    if (!nova) return false
    setLista(l => l.map(m => (m.id === id ? nova : m)))
    onMudou(nova)
    return true
  }

  async function apagar(id) {
    const feito = await fazer(() => enviar('DELETE', `/montagens/${id}`).then(() => true))
    if (!feito) return
    setLista(l => l.filter(m => m.id !== id))
    onMudou({ id, apagada: true })
  }

  return (
    <Janela titulo="Minhas montagens" tituloId="montagens-titulo" onFechar={onFechar}>
      {erro && <p className="erro-geral" role="alert">{erro}</p>}
      {!lista && !erro && <p className="recado">Carregando...</p>}
      {lista?.length === 0 && <p className="recado">Você ainda não salvou nenhuma. Monte um PC e use "Salvar montagem".</p>}
      <ul className="salvas">
        {lista?.map(m => (
          <Salva key={m.id} salva={m} onAbrir={() => onAbrir(m)} onRenomear={nome => renomear(m.id, nome)} onApagar={() => apagar(m.id)} />
        ))}
      </ul>
      <div className="janela-acoes">
        <button type="button" className="botao" onClick={onFechar}>Fechar</button>
        <button type="button" className="botao-texto" onClick={() => setApagandoConta(true)}>Apagar minha conta</button>
      </div>
      {apagandoConta && <ApagarConta onFechar={() => setApagandoConta(false)} onPronto={onFechar} />}
    </Janela>
  )
}

function Salva({ salva, onAbrir, onRenomear, onApagar }) {
  const [modo, setModo] = useState(null) // "renomear" ou "apagar"
  const { nome, atualizadaEm, montagem, foraDoCatalogo } = salva

  async function renomear(e) {
    e.preventDefault()
    if (await onRenomear(new FormData(e.currentTarget).get('nome'))) setModo(null)
  }

  return (
    <li className="salva">
      <div className="salva-dados">
        <h3>{nome}</h3>
        <p>{montagem.pecas.map(p => (p.tipo === 'MEMORIA' && montagem.kitsDeMemoria > 1 ? `${montagem.kitsDeMemoria} x ${p.nome}` : p.nome)).join(', ')}</p>
        {foraDoCatalogo.map(f => <p key={f.tipo} className="aviso-peca AVISO">{avisoDeFora(f)}</p>)}
        <small>{data.format(new Date(atualizadaEm))}</small>
      </div>
      <strong className="salva-total">{brl(montagem.total)}</strong>
      {modo === null && (
        <div className="salva-acoes">
          <button type="button" className="botao" onClick={onAbrir}>Abrir</button>
          <button type="button" className="botao contorno-botao" onClick={() => setModo('renomear')}>Renomear</button>
          <button type="button" className="botao contorno-botao" onClick={() => setModo('apagar')}>Apagar</button>
        </div>
      )}
      {modo === 'renomear' && (
        <form className="salva-acoes" onSubmit={renomear}>
          <Campo rotulo="Novo nome" name="nome" defaultValue={nome} maxLength={80} autoFocus />
          <button type="submit" className="botao">Salvar nome</button>
          <button type="button" className="botao contorno-botao" onClick={() => setModo(null)}>Cancelar</button>
        </form>
      )}
      {modo === 'apagar' && (
        <div className="salva-acoes" role="alert">
          <p>Apagar "{nome}"? Não dá para desfazer.</p>
          <button type="button" className="botao perigo" onClick={onApagar}>Apagar</button>
          <button type="button" className="botao contorno-botao" onClick={() => setModo(null)} autoFocus>Cancelar</button>
        </div>
      )}
    </li>
  )
}

export function avisoDeFora({ tipo, codigo }) {
  const t = tipoPorId(tipo)
  return `${t.artigo === 'as' ? 'As' : t.artigo === 'a' ? 'A' : 'O'} ${nomeNaFrase(t)} desta montagem (${codigo}) ${t.artigo === 'as' ? 'saíram' : 'saiu'} do catálogo.`
}

function ApagarConta({ onFechar, onPronto }) {
  const { apagarConta } = useConta()
  const [erro, setErro] = useState(null)

  async function confirmar(e) {
    e.preventDefault()
    try {
      await apagarConta(new FormData(e.currentTarget).get('senha'))
      onPronto()
    } catch (falha) {
      setErro(falha.campos?.senha ?? falha.message)
    }
  }

  return (
    <Janela titulo="Apagar minha conta" tituloId="apagar-titulo" classe="estreita" comFormulario onFechar={onFechar}>
      <p className="recado-da-janela">A conta e todas as montagens salvas somem de vez. Não dá para desfazer.</p>
      <form className="formulario" onSubmit={confirmar} noValidate>
        <Campo rotulo="Sua senha, para confirmar" name="senha" type="password" autoComplete="current-password" erro={erro} autoFocus />
        <button type="submit" className="botao perigo">Apagar a conta e as montagens</button>
        <button type="button" className="botao contorno-botao" onClick={onFechar}>Cancelar</button>
      </form>
    </Janela>
  )
}
