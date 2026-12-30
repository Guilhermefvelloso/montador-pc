import { Navigate, useLocation, useNavigate } from 'react-router'
import Credito from '../componentes/Credito'
import { fotoDe } from '../componentes/Foto'
import Topo from '../componentes/Topo'
import { useTitulo } from '../componentes/useTitulo'
import { useConta } from '../conta/conta'
import { useFluxoDaConta } from '../conta/useFluxoDaConta'
import PcMontado from '../montador/componentes/PcMontado'
import { useBusca } from '../montador/hooks/useBusca'
import { luzesDe } from '../montador/luz'
import { brl } from '../montador/tipos'
import { pecasAbertas } from '../montador/ultimaMontagem'

const DEPOIS = '/minhas-montagens'

// Entrar e criar conta. Quem veio de uma montagem volta para ela com as peças.
export default function Entrar({ criando = false }) {
  useTitulo(criando ? 'Criar conta' : 'Entrar')
  const { conta } = useConta()
  const { state } = useLocation()
  const destino = state?.voltar ?? DEPOIS
  const pecas = pecasAbertas()

  if (conta) return <Navigate to={destino} replace />
  // Quem já entrou neste navegador deve seguir direto: o formulário só aparece se a sessão tiver vencido
  const conferindo = conta === undefined
  return (
    <div className="entrar">
      <Topo />
      <main id="conteudo" tabIndex={-1}>
        {pecas ? <SuaMontagem pecas={pecas} /> : <UmPc />}
        <div className={`entrar-formulario ${conferindo ? 'conferindo' : ''}`}>
          {/* A chave recomeça o formulário ao trocar de endereço e quando a conferência da conta termina */}
          <Passos key={`${criando} ${conferindo}`} criando={criando} conferindo={conferindo} />
        </div>
      </main>
    </div>
  )
}

function Passos({ criando, conferindo }) {
  const { state } = useLocation()
  const navigate = useNavigate()
  const { titulo, texto, corpo } = useFluxoDaConta({
    primeira: criando ? 'criar' : 'entrar',
    email: state?.email,
    onTelaMudou: (tela, email) => {
      if ((tela === 'criar') !== criando) {
        navigate(criando ? '/entrar' : '/criar-conta', { state: { ...state, email }, replace: true })
      }
    },
    onPronto: () => {}, // com a conta aberta, a página já leva ao destino
  })
  return (
    <>
      <h1>{titulo}</h1>
      {conferindo && <p className="espera" role="status">Conferindo se você já entrou...</p>}
      <p>{texto ?? state?.recado ?? (criando
        ? 'Com uma conta, as suas montagens ficam guardadas e abrem em qualquer computador ou celular.'
        : 'Abra as montagens que você salvou e continue de onde parou.')}</p>
      {corpo}
    </>
  )
}

const UmPc = () => (
  <div className="entrar-foto"><img src={fotoDe('entrar')} alt="" /><Credito nome="entrar" /></div>
)

// Quem estava montando vê o próprio PC, do jeito que deixou
function SuaMontagem({ pecas }) {
  const { dados, erro } = useBusca(`/montagem?${pecas}`)
  if (erro) return <UmPc />
  return (
    <div className="entrar-foto no-preto">
      <div className="entrar-pc"><PcMontado {...luzesDe(dados)} tamanhos="(max-width: 820px) 100vw, 60vw" /></div>
      {dados && (
        <p className="entrar-montagem">
          <strong>Sua montagem continua aqui</strong>
          {dados.pecas.length === 1 ? '1 peça' : `${dados.pecas.length} peças`}, {brl(dados.total)}
        </p>
      )}
      <Credito nome="pc-montado" />
    </div>
  )
}
