import Rodape from '../componentes/Rodape'
import Topo from '../componentes/Topo'
import { useTitulo } from '../componentes/useTitulo'
import Aparencia from '../configuracoes/Aparencia'
import { Aparelhos, Apagar, Email, Perfil, Senha } from '../configuracoes/DaConta'
import { useConta } from '../conta/conta'

const DA_CONTA = [
  ['Perfil', Perfil],
  ['E-mail', Email],
  ['Senha', Senha],
  ['Outros aparelhos', Aparelhos],
  ['Apagar conta', Apagar],
]

// Sem conta, só a aparência, que fica guardada no navegador. Com conta, tudo.
export default function Configuracoes() {
  useTitulo('Configurações')
  const { conta } = useConta()
  return (
    <>
      <Topo />
      <main id="conteudo" tabIndex={-1} className="pagina">
        <h1>Configurações</h1>
        <div className="configuracoes">
          <Parte titulo="Aparência"><Aparencia /></Parte>
          {conta && DA_CONTA.map(([titulo, Conteudo]) => <Parte key={titulo} titulo={titulo}><Conteudo /></Parte>)}
        </div>
      </main>
      <Rodape />
    </>
  )
}

function Parte({ titulo, children }) {
  return (
    <section aria-label={titulo}>
      <h2>{titulo}</h2>
      <div className="configuracoes-dentro">{children}</div>
    </section>
  )
}
