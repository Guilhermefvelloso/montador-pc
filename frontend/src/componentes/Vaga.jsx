const VAGAS = import.meta.glob('../fotos/vagas/*.webp', { eager: true, import: 'default' })

// O lugar da peça que falta: o recorte dela na bancada, como na espuma de uma caixa de ferramentas.
export default function Vaga({ tipo }) {
  const foto = VAGAS[`../fotos/vagas/${tipo.toLowerCase().replaceAll('_', '-')}.webp`]
  return <span className="vaga" style={{ '--vaga': `url("${foto}")` }}><img src={foto} alt="" width="600" height="450" /></span>
}
