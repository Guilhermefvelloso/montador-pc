import { useState } from 'react'
import Janela from '../componentes/Janela'
import FormularioDaConta from './FormularioDaConta'

export default function JanelaDaConta({ criar = false, recado, onPronto, onFechar }) {
  const [criando, setCriando] = useState(criar)
  return (
    <Janela titulo={criando ? 'Criar conta' : 'Entrar'} tituloId="conta-titulo" classe="estreita" comFormulario onFechar={onFechar}>
      {recado && <p className="recado-da-janela">{recado}</p>}
      <FormularioDaConta key={String(criando)} criando={criando} onTrocar={() => setCriando(c => !c)} onPronto={onPronto} />
      <button type="button" className="botao-texto" onClick={onFechar}>Agora não</button>
    </Janela>
  )
}
