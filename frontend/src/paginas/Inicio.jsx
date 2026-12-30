import { Navigate, useSearchParams } from 'react-router'
import Rodape from '../componentes/Rodape'
import { useNaTela } from '../componentes/useNaTela'
import { useTitulo } from '../componentes/useTitulo'
import Abertura from '../inicio/Abertura'
import Conferencias from '../inicio/Conferencias'
import Prontas from '../inicio/Prontas'
import { useBusca } from '../montador/hooks/useBusca'
import { TIPOS } from '../montador/tipos'
import FormularioDoOrcamento from '../orcamento/FormularioDoOrcamento'

// A montagem que aparece na abertura: a do meio
const DA_ABERTURA = 1

export default function Inicio() {
  const [params] = useSearchParams()
  // Links de antes do site ter página inicial: a montagem ficava em "/?processador=..."
  if (TIPOS.some(t => params.has(t.campo))) return <Navigate to={`/montador?${params}`} replace />
  return <Pagina />
}

function Pagina() {
  useTitulo(null)
  const prontas = useBusca('/montagem/prontas')
  const [valor, vistoValor] = useNaTela({ umaVez: true, quanto: 0.4 })
  return (
    <>
      <Abertura pronta={prontas.dados?.[DA_ABERTURA]} falhou={Boolean(prontas.erro)} />
      <section ref={valor} className={`pelo-valor ${vistoValor ? 'visto' : ''}`} aria-labelledby="valor-titulo">
        <h2 id="valor-titulo">Quanto você quer gastar?</h2>
        <p>O site escolhe um PC completo que cabe no valor. Depois você troca o que quiser.</p>
        <FormularioDoOrcamento />
      </section>
      <Prontas busca={prontas} />
      <Conferencias />
      <Rodape />
    </>
  )
}
