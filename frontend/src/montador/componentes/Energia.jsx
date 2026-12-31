import Contado from '../../componentes/Contado'
import { estadoDaPeca, numero, pecaDe } from '../tipos'

const watts = w => `${w} W`

// Consumo, fonte recomendada e a fonte escolhida. A escala vai até a maior das potências; o risco marca o recomendado.
export default function Energia({ montagem }) {
  const { consumoWatts: consumo, fonteRecomendadaWatts: recomendada } = montagem
  const fonte = numero(pecaDe(montagem, 'FONTE'), 'Potência')
  const maximo = Math.max(consumo, recomendada, fonte)
  const parte = w => ({ '--parte': w / maximo })
  const nivel = fonte ? estadoDaPeca(montagem, 'FONTE') : '' // quem decide é a API
  return (
    <div className={`energia ${nivel}`}>
      <dl>
        <div><dt>Consumo</dt><dd><Contado valor={consumo} formato={watts} /></dd></div>
        <div><dt>Fonte recomendada</dt><dd>{consumo > 0 ? <Contado valor={recomendada} formato={watts} /> : 'a calcular'}</dd></div>
        {fonte > 0 && <div><dt>Sua fonte</dt><dd className="energia-fonte">{fonte} W</dd></div>}
      </dl>
      {consumo > 0 && (
        <div className="medidor" aria-hidden="true">
          {fonte > 0 && <i className="medidor-fonte" style={parte(fonte)} />}
          <i className="medidor-consumo" style={parte(consumo)} />
          <i className="medidor-marca" style={parte(recomendada)} />
        </div>
      )}
    </div>
  )
}
