import { useState } from 'react'
import Campo from '../componentes/Campo'

const CASAS = 6

// Um campo de verdade com seis casas desenhadas atrás. Colar "482 913" ou o e-mail inteiro também serve.
export default function CampoDoCodigo({ erro, valor, certo, onMudar }) {
  const [foco, setFoco] = useState(false)
  return (
    <Campo rotulo="Código de 6 números" name="codigo" className={`codigo ${certo ? 'certo' : ''}`} readOnly={certo} autoComplete="one-time-code" inputMode="numeric"
      autoFocus erro={erro} ajuda="Ele vale por 10 minutos. Se não achar o e-mail, olhe também no spam."
      value={valor} onChange={e => onMudar(numeros(e.target.value))}
      onFocus={() => setFoco(true)} onBlur={() => setFoco(false)}
      antes={(
        <span className="codigo-casas" aria-hidden="true">
          {Array.from({ length: CASAS }, (_, i) => (
            <i key={i} style={{ '--casa': i }} className={!certo && foco && i === Math.min(valor.length, CASAS - 1) ? 'atual' : ''} />
          ))}
        </span>
      )} />
  )
}

// De um texto colado, o que vale é o primeiro grupo de seis números; digitando, tudo o que for número
function numeros(texto) {
  return texto.match(/(?<!\d)\d{3} ?\d{3}(?!\d)/)?.[0].replace(' ', '') ?? texto.replace(/\D/g, '').slice(0, CASAS)
}
