import { useEffect, useState } from 'react'
import { Link, NavLink, useLocation } from 'react-router'
import { useConta } from '../conta/conta'
import { caminhoDoMontador } from '../montador/ultimaMontagem'
import Engrenagem from './Engrenagem'
import Marca from './Marca'
import { avisar } from './recado'

const DA_CONTA = ['/entrar', '/criar-conta'] // nessas telas, o botão Entrar não leva a lugar nenhum

// Cabeçalho de todas as telas. No celular vira um menu; children são as ações da tela.
export default function Topo({ sobreFoto = false, children }) {
  const { conta, sair } = useConta()
  const { pathname, search } = useLocation()
  const [aberto, setAberto] = useState(false)
  useEffect(() => setAberto(false), [pathname, search])
  // A janela cresceu e o menu voltou para o topo
  useEffect(() => {
    const largo = matchMedia('(min-width: 1241px)')
    const fechar = () => setAberto(false)
    largo.addEventListener('change', fechar)
    return () => largo.removeEventListener('change', fechar)
  }, [])

  // Quem entra no meio de uma montagem volta para ela com as peças
  const noMontador = pathname.startsWith('/montador')
  const estado = noMontador ? { voltar: pathname + search } : undefined
  // Dentro do montador vale o endereço de agora: a cópia guardada só muda depois de a tela desenhar
  const montador = noMontador ? `/montador${search}` : caminhoDoMontador()

  return (
    <header className={`topo ${sobreFoto ? 'sobre-foto' : ''}`}>
      <Link to="/" className="marca"><Marca />Montador de PC</Link>
      {/* Com o menu recolhido, a conta continua à vista */}
      {conta === null && !DA_CONTA.includes(pathname) && <Link to="/entrar" state={estado} className="botao segundo pequeno topo-entrar">Entrar</Link>}
      {conta && <Link to="/minhas-montagens" className="topo-entrar topo-nome" aria-label={`Minhas montagens, conta de ${conta.nome}`}>{conta.nome.split(' ')[0]}</Link>}
      <button type="button" className="topo-menu" aria-expanded={aberto} aria-controls="menu" onClick={() => setAberto(a => !a)}>
        {aberto ? 'Fechar' : 'Menu'}
      </button>
      <div id="menu" className={`menu ${aberto ? 'aberto' : ''}`}>
        <nav aria-label="Principal">
          <NavLink to={montador}>Montador</NavLink>
          <NavLink to="/por-orcamento">Por orçamento</NavLink>
          <Link to="/#prontas" onClick={() => setAberto(false)}>Montagens prontas</Link>
          {conta && <NavLink to="/minhas-montagens">Minhas montagens</NavLink>}
          <NavLink to="/configuracoes" className="menu-configuracoes">Configurações</NavLink>
        </nav>
        {children && <div className="topo-acoes">{children}</div>}
        <div className="topo-conta">
          {conta === null && (
            <>
              <Link to="/entrar" state={estado}>Entrar</Link>
              <Link to="/criar-conta" state={estado} className="botao segundo pequeno">Criar conta</Link>
            </>
          )}
          {conta && (
            <>
              <span className="topo-nome">{conta.nome.split(' ')[0]}</span>
              <button type="button" onClick={() => sair().catch(e => avisar(e.message))}>Sair</button>
            </>
          )}
        </div>
      </div>
      <NavLink to="/configuracoes" className="topo-engrenagem" aria-label="Configurações" title="Configurações"><Engrenagem /></NavLink>
    </header>
  )
}
