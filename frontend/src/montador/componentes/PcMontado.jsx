import { useState } from 'react'
import { estadoDaPeca, nomeNaFrase, numero, tipoPorId, TIPOS } from '../tipos'
import { Credito } from './Detalhe'
import { creditoDe } from './Foto'

const FOTO = creditoDe('pc-montado')

// Onde cada peça fica na foto, em % da largura e da altura. "rotulo" é o lugar do botão.
const LUGARES = {
  GABINETE: {
    rotulo: [86, 91],
    contorno: ['1,1 99,1 99,99 1,99'],
    areas: ['0,0 100,0 100,4 0,4', '0,0 3,0 3,100 0,100', '97,0 100,0 100,100 97,100', '0,96 100,96 100,100 0,100', '55,11 77,11 77,45 55,45', '69,66 100,66 100,100 69,100'],
  },
  PLACA_MAE: { rotulo: [21, 15], areas: ['8,11 55,11 55,45 14,45 8,38'] },
  PROCESSADOR: { rotulo: [33, 30], areas: ['25,22 40,22 42,29 44,37 48,34 62,16 72,8 82,8 82,12 72,14 55,34 46,43 41,45 40,39 25,39'] },
  MEMORIA: { rotulo: [48, 21], areas: ['43,16 51,16 51,42 43,42'] },
  ARMAZENAMENTO: { rotulo: [27, 42], areas: ['14,39 40,39 40,45 14,45'] },
  PLACA_DE_VIDEO: { rotulo: [38, 56], areas: ['4,44 75,44 75,66 44,67 43,75 38,75 38,67 4,66'] },
  FONTE: { rotulo: [33, 84], areas: ['2,67 68,67 68,97 2,97'] },
  VENTOINHA: { rotulo: [87, 47], areas: ['77,9 98,9 98,83 77,83', '8,3 82,3 82,9 8,9', '2,17 10,17 10,42 2,42'] },
}

// De baixo para cima: o que fica por cima recebe o clique
const CAMADAS = ['GABINETE', 'PLACA_MAE', 'FONTE', 'ARMAZENAMENTO', 'PLACA_DE_VIDEO', 'VENTOINHA', 'PROCESSADOR', 'MEMORIA'].map(tipoPorId)

// Foto real de um PC aberto. Ela começa apagada, e cada parte acende quando a peça é escolhida.
export default function PcMontado({ montagem, ligado, aberto, onAbrir }) {
  const [falhou, setFalhou] = useState(false)
  const gabinete = montagem?.pecas.find(p => p.tipo === 'GABINETE')

  function acesa(tipo) {
    if (tipo === 'VENTOINHA' && numero(gabinete, 'Ventoinhas') > 0) return true
    return Boolean(montagem?.pecas.some(p => p.tipo === tipo))
  }

  if (falhou) {
    return <p className="pc-foto palco-recado">A foto do PC montado vem da internet e não carregou. As peças ao lado funcionam normalmente.</p>
  }
  return (
    <figure className="pc-foto">
      <div className="pc-quadro">
        <svg viewBox="0 0 100 100" role="img" aria-label="Foto de um PC montado e aberto, com as partes que você já escolheu acesas">
          <defs>
            <filter id="pc-borrar" x="-10%" y="-10%" width="120%" height="120%"><feGaussianBlur stdDeviation="0.9" /></filter>
            <mask id="pc-acesas" maskUnits="userSpaceOnUse" x="0" y="0" width="100" height="100">
              <g fill="#fff" filter="url(#pc-borrar)">
                {TIPOS.map(t => LUGARES[t.id].areas.map(a => (
                  <polygon key={a} points={a} className={`pc-luz ${acesa(t.id) ? 'acesa' : ''}`} />
                )))}
              </g>
              <rect width="100" height="100" fill="#fff" className={`pc-luz ${ligado ? 'acesa' : ''}`} />
            </mask>
          </defs>
          <image href={FOTO.grande} width="100" height="100" className="pc-apagado" onError={() => setFalhou(true)} />
          <image href={FOTO.grande} width="100" height="100" mask="url(#pc-acesas)" />
          {CAMADAS.map(t => (
            <g key={t.id} className={`pc-area ${estadoDaPeca(montagem, t.id)} ${aberto === t.id && !ligado ? 'ativa' : ''}`} onClick={() => onAbrir(t.id)}>
              <title>{t.nome}</title>
              {(LUGARES[t.id].contorno ?? LUGARES[t.id].areas).map(a => <polygon key={a} points={a} />)}
            </g>
          ))}
        </svg>
        {TIPOS.filter(t => !acesa(t.id)).map(t => (
          <button key={t.id} type="button" className={`pc-rotulo ${aberto === t.id ? 'ativa' : ''}`}
            style={{ left: `${LUGARES[t.id].rotulo[0]}%`, top: `${LUGARES[t.id].rotulo[1]}%` }}
            aria-label={`Escolher ${t.artigo} ${nomeNaFrase(t)}`} onClick={() => onAbrir(t.id)}>
            {t.nome}
          </button>
        ))}
      </div>
      <figcaption>Exemplo de PC montado, não são as suas peças. <Credito credito={FOTO} /></figcaption>
    </figure>
  )
}
