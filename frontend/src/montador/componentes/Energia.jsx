import { numero, pecaDe } from '../tipos'

// Consumo, fonte recomendada e a fonte escolhida. A escala vai até a maior das potências; o risco marca o recomendado.
export default function Energia({ montagem }) {
  const { consumoWatts: consumo, fonteRecomendadaWatts: recomendada } = montagem
  const fonte = numero(pecaDe(montagem, 'FONTE'), 'Potência')
  const maximo = Math.max(consumo, recomendada, fonte)
  const pct = w => `${(w / maximo) * 100}%`
  const nivel = !fonte ? '' : fonte < consumo ? 'erro' : fonte < recomendada ? 'aviso' : 'ok'
  return (
    <div className={`energia ${nivel}`}>
      <dl>
        <div><dt>Consumo</dt><dd>{consumo > 0 ? `${consumo} W` : '0 W'}</dd></div>
        <div><dt>Fonte recomendada</dt><dd>{consumo > 0 ? `${recomendada} W` : 'a calcular'}</dd></div>
        {fonte > 0 && <div><dt>Sua fonte</dt><dd className="energia-fonte">{fonte} W</dd></div>}
      </dl>
      {consumo > 0 && (
        <div className="medidor" aria-hidden="true">
          {fonte > 0 && <i className="medidor-fonte" style={{ width: pct(fonte) }} />}
          <i className="medidor-consumo" style={{ width: pct(consumo) }} />
          <i className="medidor-marca" style={{ left: pct(recomendada) }} />
        </div>
      )}
    </div>
  )
}
