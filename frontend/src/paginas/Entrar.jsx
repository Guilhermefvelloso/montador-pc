import { Navigate, useLocation, useNavigate } from 'react-router'
import Credito from '../componentes/Credito'
import { fotoDe } from '../componentes/Foto'
import Topo from '../componentes/Topo'
import { useTitulo } from '../componentes/useTitulo'
import { useConta } from '../conta/conta'
import FormularioDaConta from '../conta/FormularioDaConta'

const DEPOIS = '/minhas-montagens'

// Entrar e criar conta. Quem veio de uma montagem volta para ela com as peças.
export default function Entrar({ criando = false }) {
  useTitulo(criando ? 'Criar conta' : 'Entrar')
  const { conta } = useConta()
  const { state } = useLocation()
  const navigate = useNavigate()
  const destino = state?.voltar ?? DEPOIS

  if (conta) return <Navigate to={destino} replace />
  return (
    <div className="entrar">
      <Topo />
      <main id="conteudo" tabIndex={-1}>
        <div className="entrar-foto">
          <img src={fotoDe('entrar')} alt="" />
          <Credito nome="entrar" />
        </div>
        <div className="entrar-formulario">
          <h1>{criando ? 'Criar conta' : 'Entrar'}</h1>
          <p>{state?.recado ?? (criando
            ? 'Com uma conta, as suas montagens ficam guardadas e abrem em qualquer computador.'
            : 'Abra as montagens que você salvou e continue de onde parou.')}</p>
          <FormularioDaConta key={String(criando)} criando={criando} email={state?.email}
            onTrocar={email => navigate(criando ? '/entrar' : '/criar-conta', { state: { ...state, email }, replace: true })} onPronto={() => {}} />
        </div>
      </main>
    </div>
  )
}
