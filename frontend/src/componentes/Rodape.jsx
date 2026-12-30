import { Link } from 'react-router'
import { caminhoDoMontador } from '../montador/ultimaMontagem'
import Marca from './Marca'

export default function Rodape() {
  return (
    <footer className="rodape">
      <p className="marca"><Marca />Montador de PC</p>
      <nav aria-label="Rodapé">
        <Link to={caminhoDoMontador()}>Montador</Link>
        <Link to="/por-orcamento">Por orçamento</Link>
        <Link to="/#prontas">Montagens prontas</Link>
        <Link to="/minhas-montagens">Minhas montagens</Link>
        <Link to="/creditos">Créditos das fotos</Link>
        <a href="/swagger-ui.html">Documentação da API</a>
      </nav>
      <p className="rodape-nota">Projeto de demonstração, com algumas peças de cada tipo e preços ilustrativos. O site confere as peças, não vende.</p>
    </footer>
  )
}
