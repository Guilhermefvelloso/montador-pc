import { Link } from 'react-router'
import { useMontador } from '../contexto'
import { comArtigo, tipoPorId } from '../tipos'

// O que não encaixa, por quê e o caminho para trocar cada peça envolvida.
export default function Problemas() {
  const { montagem, irPara } = useMontador()
  const problemas = montagem?.problemas ?? []
  const erros = problemas.some(p => p.nivel === 'ERRO')
  return (
    <section className={`problemas ${problemas.length ? '' : 'nenhum'}`} aria-live="polite">
      {problemas.length > 0 && <h2>{erros ? 'Estas peças não funcionam juntas' : 'Encaixa, mas pede atenção'}</h2>}
      <ul>
        {problemas.map(p => (
          <li key={p.titulo} className={p.nivel}>
            <p><strong>{p.titulo}.</strong> {p.mensagem}</p>
            <p className="problema-trocas">
              {p.pecas.map(tipoPorId).map(t => <Link key={t.id} to={irPara(t.id)}>Trocar {comArtigo(t)}</Link>)}
            </p>
          </li>
        ))}
      </ul>
    </section>
  )
}
