import { useEffect, useRef } from 'react'
import { Link } from 'react-router'
import { useMontador } from '../contexto'
import { useConflito } from '../hooks/useConflito'
import { luzesDe } from '../luz'
import { estadoDaPeca, textoDoEstado, TIPOS } from '../tipos'
import PcMontado from './PcMontado'

// Na vitrine, o PC fica ao lado, de perto no lugar da peça, com o caminho para os outros tipos.
export default function PalcoLateral({ tipo, daPeca = false }) {
  const { montagem, irPara } = useMontador()
  const lista = useRef(null)
  const conflito = useConflito(montagem, 'lista')

  // No celular os tipos correm para o lado: o aberto vai para o meio
  useEffect(() => {
    const { current: ul } = lista
    const aberto = ul.querySelector('[aria-current]')
    ul.scrollLeft = aberto.offsetLeft - (ul.clientWidth - aberto.offsetWidth) / 2
  }, [tipo])

  return (
    <aside className={`lateral ${daPeca ? 'da-peca' : ''}`} aria-label="Seu PC">
      <div className="lateral-presa">
        <div className="lateral-foto">
          <PcMontado {...luzesDe(montagem)} foco={tipo.id} tamanhos="1100px" />
          <Link className="palco-visao voltar" to={irPara()}>
            <svg viewBox="0 0 16 16" aria-hidden="true"><path d="M10 3L5 8l5 5" /></svg>Ver o PC inteiro
          </Link>
        </div>
        <nav aria-label="Tipos de peça">
          <ul ref={lista}>
            {TIPOS.map(t => {
              const estado = estadoDaPeca(montagem, t.id)
              return (
                <li key={t.id}>
                  <Link to={irPara(t.id)} className={`${estado} ${conflito.includes(t.id) ? 'conflito' : ''}`} aria-current={t.id === tipo.id ? 'page' : undefined}>
                    <i className="pino" aria-hidden="true" />{t.nome}
                    <span className="lateral-estado"><span className={estado === 'ok' ? 'so-leitor' : ''}>{textoDoEstado(montagem, t.id)}</span></span>
                  </Link>
                </li>
              )
            })}
          </ul>
        </nav>
      </div>
    </aside>
  )
}
