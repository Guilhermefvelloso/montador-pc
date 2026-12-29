// Diz se a peça encaixa no que já foi escolhido e, se não, por quê.
export default function Encaixe({ opcao: { situacao, problemas }, temOutras }) {
  if (situacao === 'COMPATIVEL') {
    return temOutras ? <p className="encaixe ok"><Sinal tipo="ok" /><span>Encaixa na sua montagem</span></p> : null
  }
  const erro = situacao === 'INCOMPATIVEL'
  return (
    <p className={`encaixe ${erro ? 'erro' : 'aviso'}`}>
      <Sinal tipo={erro ? 'erro' : 'aviso'} />
      <span>
        <strong>{erro ? 'Não encaixa.' : 'Encaixa, com atenção.'}</strong>{' '}
        {problemas.map(p => p.mensagem).join(' ')}
      </span>
    </p>
  )
}

const DESENHOS = {
  ok: 'M3.5 8.5l3 3 6-7',
  erro: 'M4 4l8 8M12 4l-8 8',
  aviso: 'M8 3v6.5M8 12.2v.6',
}

function Sinal({ tipo }) {
  return <svg className="sinal" viewBox="0 0 16 16" aria-hidden="true"><path d={DESENHOS[tipo]} /></svg>
}
