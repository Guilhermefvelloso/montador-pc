import { creditoDe, fotoDe } from './Foto'

// Autor, link e licença, sempre juntos: é o que a licença de cada foto pede.
// A nota diz o que a foto tem de diferente da peça.
export default function Credito({ nome, prefixo = 'Foto: ' }) {
  const credito = creditoDe(nome)
  if (!credito) return null
  return (
    <span className="credito">
      {prefixo}
      <a href={credito.pagina} target="_blank" rel="noreferrer">{credito.autor}</a>,{' '}
      <a href={credito.licencaUrl} target="_blank" rel="noreferrer">{credito.licenca}</a>
      {credito.mudanca && `, ${credito.mudanca}`}
      {credito.nota && `. ${credito.nota}`}
    </span>
  )
}

// Legenda da foto de uma peça: o crédito ou, sem foto real, o aviso.
export function LegendaDaFoto({ peca }) {
  if (!fotoDe(peca.codigo)) return <span className="credito">Imagem ilustrativa. Ainda não temos a foto desta peça.</span>
  return <Credito nome={peca.codigo} />
}
