import { useState } from 'react'
import { enviar } from '../../api/http'
import Campo from '../../componentes/Campo'
import Janela from '../../componentes/Janela'
import { LoginCancelado, useConta } from '../../conta/conta'

// Salva a montagem. Se ela veio de "Minhas montagens", dá para salvar por cima ou como nova.
export default function Salvar({ salva, selecao, onSalva, onFechar }) {
  const { comLogin } = useConta()
  const [nome, setNome] = useState(salva?.nome ?? '')
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)

  async function salvar(porCima) {
    setErro(null)
    setEnviando(true)
    try {
      const pedido = { nome, pecas: selecao }
      onSalva(await comLogin(() => (porCima
        ? enviar('PUT', `/montagens/${salva.id}`, pedido)
        : enviar('POST', '/montagens', pedido))))
    } catch (e) {
      setEnviando(false)
      if (e instanceof LoginCancelado) return
      setErro(porCima && e.status === 404 && !e.campos.nome
        ? 'Essa montagem não está mais na sua conta. Salve como nova.'
        : e.campos?.nome ?? e.message)
    }
  }

  return (
    <Janela titulo="Salvar montagem" tituloId="salvar-titulo" comFormulario onFechar={onFechar}>
      <form className="formulario" noValidate onSubmit={e => { e.preventDefault(); salvar(Boolean(salva)) }}>
        {/* Com "off" o Chrome ainda oferece o nome da pessoa. Um valor que ele não conhece desliga isso */}
        <Campo rotulo="Nome da montagem" name="montagem" semSugestao autoComplete="nome-da-montagem" value={nome} onChange={e => setNome(e.target.value)} maxLength={80}
          placeholder="PC da sala" erro={erro} autoFocus />
        <button type="submit" className="botao" disabled={enviando}>{salva ? 'Salvar por cima' : 'Salvar'}</button>
        {salva && (
          <button type="button" className="botao segundo" disabled={enviando} onClick={() => salvar(false)}>
            Salvar como nova
          </button>
        )}
        <button type="button" className="link" onClick={onFechar}>Cancelar</button>
      </form>
    </Janela>
  )
}
