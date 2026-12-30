import { escolher, useMovimentoReduzido, useTemaEscolhido } from '../componentes/aparencia'

export default function Aparencia() {
  const reduzido = useMovimentoReduzido()
  return (
    <>
      <Escolha nome="tema" pergunta="Tema" valor={useTemaEscolhido()}
        ajuda="A escolha fica guardada neste navegador."
        opcoes={[['claro', 'Claro'], ['escuro', 'Escuro'], ['sistema', 'Do sistema']]}
        onMudar={tema => escolher({ tema: tema === 'sistema' ? undefined : tema })} />
      <Escolha nome="movimento" pergunta="Animações" valor={reduzido ? 'reduzido' : 'ligado'}
        ajuda="Reduzidas, as telas mudam na hora e nada fica se mexendo."
        opcoes={[['ligado', 'Ligadas'], ['reduzido', 'Reduzidas']]} onMudar={movimento => escolher({ movimento })} />
    </>
  )
}

function Escolha({ nome, pergunta, ajuda, valor, opcoes, onMudar }) {
  return (
    <fieldset className="escolha">
      <legend>{pergunta}</legend>
      <div className="escolha-opcoes">
        {opcoes.map(([id, rotulo]) => (
          <label key={id}>
            <input type="radio" name={nome} value={id} checked={valor === id} onChange={() => onMudar(id)} />
            <span>{rotulo}</span>
          </label>
        ))}
      </div>
      {ajuda && <p className="campo-nota">{ajuda}</p>}
    </fieldset>
  )
}
