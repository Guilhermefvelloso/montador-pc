import Credito from '../componentes/Credito'
import Foto, { creditoDe, fotoDe } from '../componentes/Foto'
import Rodape from '../componentes/Rodape'
import Topo from '../componentes/Topo'
import { useTitulo } from '../componentes/useTitulo'
import { useBusca } from '../montador/hooks/useBusca'
import { TIPOS } from '../montador/tipos'

const DO_SITE = [
  ['capa', 'Página inicial'],
  ['pc-montado', 'PC do montador, escurecido até as peças serem escolhidas'],
  ['entrar', 'Entrar e criar conta'],
]

// As licenças pedem o nome do autor em cada foto; aqui ficam todas juntas.
export default function Creditos() {
  useTitulo('Créditos das fotos')
  const { dados, erro, tentarDeNovo } = useBusca('/pecas')
  return (
    <>
      <Topo />
      <main id="conteudo" tabIndex={-1} className="pagina">
        <h1>Créditos das fotos</h1>
        <p className="pagina-texto">
          As fotos são do Wikimedia Commons. Nas das peças, tiramos o fundo e acertamos a luz; onde houve retoque, está
          escrito. A foto alterada continua com a licença da original, que está no link do autor.
        </p>
        {erro && (
          <div className="faixa erro" role="alert">
            <p>{erro}</p>
            <button type="button" className="botao pequeno" onClick={tentarDeNovo}>Tentar de novo</button>
          </div>
        )}
        <section>
          <h2>Fotos do site</h2>
          <ul className="lista-de-creditos">
            {DO_SITE.map(([nome, onde]) => (
              <li key={nome}>
                <img className="inteira" src={fotoDe(nome)} alt="" loading="lazy" />
                <p><strong>{onde}</strong><Credito nome={nome} /></p>
              </li>
            ))}
          </ul>
        </section>
        {TIPOS.map(t => {
          const pecas = (dados ?? []).filter(p => p.tipo === t.id && creditoDe(p.codigo))
          return pecas.length > 0 && (
            <section key={t.id}>
              <h2>{t.nome}</h2>
              <ul className="lista-de-creditos">
                {pecas.map(p => (
                  <li key={p.codigo}><Foto peca={p} /><p><strong>{p.marca} {p.nome}</strong><Credito nome={p.codigo} /></p></li>
                ))}
              </ul>
            </section>
          )
        })}
      </main>
      <Rodape />
    </>
  )
}
