export default function BotaoDeEscolher({ peca, escolhida, contra, onClick }) {
  const texto = escolhida ? 'Remover' : contra ? 'Escolher mesmo assim' : 'Escolher'
  return (
    <button type="button" className={`botao ${escolhida || contra ? 'segundo' : ''}`} onClick={onClick}
      aria-label={`${texto}: ${peca.marca} ${peca.nome}`}>
      {texto}
    </button>
  )
}
