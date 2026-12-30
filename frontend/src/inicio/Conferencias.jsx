import { Link } from 'react-router'
import Foto from '../componentes/Foto'
import { useNaTela } from '../componentes/useNaTela'
import { useBusca } from '../montador/hooks/useBusca'
import { espec } from '../montador/tipos'

const CONFERE = [
  ['Processador e placa-mãe', 'Mesmo soquete, e o chipset aceita o processador.'],
  ['Memória', 'O tipo certo, quantos pentes cabem e o máximo que a placa aceita.'],
  ['Placa de vídeo', 'Se o comprimento cabe no gabinete.'],
  ['Fonte', 'Se dá conta do consumo com folga e do mínimo que a placa de vídeo pede.'],
  ['SSD', 'Se a placa-mãe aproveita a velocidade dele.'],
  ['Gabinete e ventoinhas', 'Se a placa-mãe e as ventoinhas cabem e se o ar circula.'],
]
const EXEMPLO = 'processador=core-i5-12400f&placaMae=asus-tuf-b450-plus'

// O exemplo é de verdade: a resposta vem da mesma API que confere as montagens
// e a cena repete o que a frase diz: as duas peças se aproximam, não encaixam e o X aparece.
export default function Conferencias() {
  const { dados } = useBusca(`/montagem?${EXEMPLO}`)
  const problema = dados?.problemas[0]
  return (
    <section className="conferencias" aria-labelledby="confere-titulo">
      <h2 id="confere-titulo">O que o site confere</h2>
      {problema && <Exemplo problema={problema} pecas={dados.pecas} />}
      <dl>
        {CONFERE.map(([oque, como]) => <div key={oque}><dt>{oque}</dt><dd>{como}</dd></div>)}
      </dl>
    </section>
  )
}

function Exemplo({ problema, pecas }) {
  const [figura, visto] = useNaTela({ umaVez: true, quanto: 0.5 })
  return (
    <figure ref={figura} className={`exemplo ${visto ? 'visto' : ''}`}>
      <div className="exemplo-pecas">
        {pecas.map(p => (
          <div key={p.codigo}>
            <Foto peca={p} />
            <p><strong>{espec(p, 'Soquete')}</strong>Soquete {p.tipo === 'PROCESSADOR' ? 'do' : 'da'} {p.nome}</p>
          </div>
        ))}
        <svg className="exemplo-x" viewBox="0 0 16 16" aria-hidden="true"><path d="M3 3l10 10M13 3L3 13" /></svg>
      </div>
      <figcaption>
        <p><strong>{problema.titulo}.</strong> {problema.mensagem}</p>
        <Link className="link" to={`/montador?${EXEMPLO}`}>Ver este exemplo no montador</Link>
      </figcaption>
    </figure>
  )
}
