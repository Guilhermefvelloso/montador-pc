import { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import Credito from '../componentes/Credito'
import Foto from '../componentes/Foto'
import { useTitulo } from '../componentes/useTitulo'
import Vaga from '../componentes/Vaga'
import Energia from './componentes/Energia'
import Linhas from './componentes/Linhas'
import Palco3D, { WEBGL } from './componentes/Palco3D'
import PcMontado from './componentes/PcMontado'
import Problemas from './componentes/Problemas'
import { useMontador } from './contexto'
import { useConflito } from './hooks/useConflito'
import { posicaoDaChamada } from './lugares'
import { luzesDe } from './luz'
import {
  brl, comArtigo, estadoDaPeca, kitsDe, motivoOpcional, nomeComKits, pecaDe, proximoPasso, TEXTO_DO_ESTADO, TIPOS,
  ventoinhasDoGabinete,
} from './tipos'

// A tela principal: o PC no meio e cada peça ao lado do lugar dela.
export default function Bancada() {
  useTitulo('Montador')
  const { montagem, selecao, pulados, irPara } = useMontador()
  const navigate = useNavigate()
  const [em3d, setEm3d] = useState(false)
  const [apontado, setApontado] = useState(null)
  const abrir = tipo => navigate(irPara(tipo))
  const proximo = montagem && proximoPasso(montagem, pulados)?.id
  const luzes = luzesDe(montagem)
  const conflito = useConflito(montagem, 'bancada')

  return (
    <div className={`bancada ${luzes.ligado && !em3d ? 'iluminada' : ''}`}>
      <h1 className="so-leitor">Montador</h1>
      <section className="palco" aria-label="Seu PC">
        {em3d
          ? <Palco3D montagem={montagem} aberto={apontado} onAbrir={abrir} />
          : (
            <>
              <div className="palco-pc">
                <PcMontado {...luzes} partida vivo conflito={conflito} apontado={apontado} onApontar={setApontado} onAbrir={abrir}
                  tamanhos="(max-width: 1100px) 100vw, 1000px" />
                <Linhas destaque={apontado ?? proximo}
                  visivel={tipo => tipo === apontado || (montagem && !pecaDe(montagem, tipo) && !motivoOpcional(montagem, tipo))} />
              </div>
              <p className="palco-credito">PC de exemplo. <Credito nome="pc-montado" /></p>
            </>
          )}
        {WEBGL && (
          <button type="button" className="palco-visao" onClick={() => setEm3d(v => !v)}>
            <span className="so-no-largo">Ver {em3d ? 'a' : 'em'} </span>{em3d ? 'foto' : '3D'}
          </button>
        )}
        <Problemas />
      </section>
      {montagem ? <Energia montagem={montagem} /> : <div className="energia" />}
      <ul className="chamadas" aria-label="Peças">
        {TIPOS.map(t => (
          <Chamada key={t.id} tipo={t} montagem={montagem} codigo={selecao[t.campo]} proximo={t.id === proximo} para={irPara(t.id)}
            apontada={apontado === t.id} conflito={conflito.includes(t.id)} onApontar={setApontado} />
        ))}
      </ul>
    </div>
  )
}

function Chamada({ tipo, montagem, codigo, proximo, para, apontada, conflito, onApontar }) {
  const peca = pecaDe(montagem, tipo.id)
  // O endereço já diz qual é a peça: a foto aparece na hora, e o nome e o preço chegam com a resposta do servidor
  const chegando = !montagem && codigo && { codigo, tipo: tipo.id }
  const daFoto = peca ?? chegando
  const estado = chegando ? 'chegando' : estadoDaPeca(montagem, tipo.id)
  const { lado, linha } = posicaoDaChamada(tipo.id)
  return (
    <li className={`chamada ${tipo.id} ${lado} ${estado} ${proximo ? 'proxima' : ''} ${apontada ? 'apontada' : ''} ${conflito ? 'conflito' : ''}`} style={{ '--fila': linha + 1 }}>
      <Link to={para} onPointerEnter={() => onApontar(tipo.id)} onPointerLeave={() => onApontar(null)}
        onFocus={() => onApontar(tipo.id)} onBlur={() => onApontar(null)}>
        <span className="chamada-foto">
          {daFoto ? <Foto key={daFoto.codigo} peca={daFoto} prioridade /> : <Vaga tipo={tipo.id} />}
        </span>
        <span className="chamada-dados">
          <span className="chamada-tipo">{peca && <i className="pino" />}{tipo.nome}</span>
          {peca ? (
            <>
              <strong className="chamada-nome">{nomeComKits(montagem, peca)}</strong>
              <span className="preco">{brl(peca.preco * kitsDe(montagem, peca))}</span>
              <span className={`chamada-estado ${estado}`}>{estado === 'ok' ? 'Trocar' : TEXTO_DO_ESTADO[estado]}</span>
              {estado === 'ok' && <span className="so-leitor">, {TEXTO_DO_ESTADO.ok}</span>}
            </>
          ) : !chegando && (
            <>
              <Dispensa montagem={montagem} tipo={tipo.id} />
              <span className={`botao pequeno ${proximo ? '' : 'segundo'}`}>Escolher<span className="so-leitor"> {comArtigo(tipo)}</span></span>
            </>
          )}
        </span>
      </Link>
    </li>
  )
}

// Quando dá para seguir sem a peça, diz por quê
function Dispensa({ montagem, tipo }) {
  if (!motivoOpcional(montagem, tipo)) return null
  if (tipo === 'PLACA_DE_VIDEO') return <span className="chamada-dispensa">Opcional: o processador já tem vídeo</span>
  const inclusas = ventoinhasDoGabinete(montagem)
  return <span className="chamada-dispensa">{inclusas === 1 ? '1 já vem no gabinete' : `${inclusas} já vêm no gabinete`}</span>
}
