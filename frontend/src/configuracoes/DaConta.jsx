import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router'
import { buscar, enviar as chamar } from '../api/http'
import Campo from '../componentes/Campo'
import { avisar } from '../componentes/recado'
import ApagarConta from '../conta/ApagarConta'
import { LoginCancelado, useConta } from '../conta/conta'
import FormularioDoCodigo from '../conta/FormularioDoCodigo'
import SenhaNova from '../conta/SenhaNova'
import { useEnvio } from './useEnvio'

const Erro = ({ children }) => children && <p className="faixa erro" role="alert">{children}</p>

export function Perfil() {
  const { conta, trocarNome } = useConta()
  const { form, enviar, aoDigitar, enviando, campos, erro } = useEnvio(({ nome }) => trocarNome(nome), () => avisar('Nome trocado.'))
  return (
    <form ref={form} className="formulario" onSubmit={enviar} onInput={aoDigitar} noValidate>
      <Erro>{erro}</Erro>
      <Campo rotulo="Nome" name="nome" autoComplete="name" maxLength={80} defaultValue={conta.nome} erro={campos.nome} />
      <button type="submit" className="botao segundo" disabled={enviando}>Salvar nome</button>
    </form>
  )
}

export function Email() {
  const { conta, codigo, cadastro, desistirDoCodigo } = useConta()
  const [trocando, setTrocando] = useState(false)
  if (codigo?.para === 'EMAIL') {
    return (
      <>
        <p>Mandamos um código para <strong>{codigo.email}</strong>. O e-mail da conta só muda quando você digitar o código aqui.</p>
        <FormularioDoCodigo onPronto={() => { setTrocando(false); avisar('E-mail trocado. Os outros aparelhos saíram da conta.') }}
          onVoltar={() => { desistirDoCodigo().catch(() => {}); setTrocando(false) }} />
      </>
    )
  }
  return (
    <>
      <p>Sua conta usa <strong>{conta.email}</strong>.</p>
      {!cadastro ? <p>Trocar o e-mail está indisponível no momento.</p>
        : trocando ? <TrocarEmail onCancelar={() => setTrocando(false)} />
          : <button type="button" className="botao segundo" onClick={() => setTrocando(true)}>Trocar e-mail</button>}
    </>
  )
}

function TrocarEmail({ onCancelar }) {
  const { pedirEmailNovo } = useConta()
  const { form, enviar, aoDigitar, enviando, campos, erro } = useEnvio(pedirEmailNovo, () => {})
  return (
    <form ref={form} className="formulario" onSubmit={enviar} onInput={aoDigitar} noValidate>
      <Erro>{erro}</Erro>
      <Campo rotulo="E-mail novo" name="email" type="email" inputMode="email" autoComplete="email" erro={campos.email} autoFocus />
      <Campo rotulo="Senha atual" name="senha" type="password" autoComplete="current-password" erro={campos.senha} />
      <Botoes enviando={enviando} onCancelar={onCancelar}>Mandar o código</Botoes>
    </form>
  )
}

export function Senha() {
  const { conta, codigo, cadastro, esqueciASenha, desistirDoCodigo } = useConta()
  const navigate = useNavigate()
  const [trocando, setTrocando] = useState(false)
  if (codigo?.para === 'SENHA') {
    return (
      <>
        <p>Mandamos um código para <strong>{codigo.email}</strong>.</p>
        <FormularioDoCodigo onVoltar={() => desistirDoCodigo().catch(() => {})}
          onSenhaTrocada={() => navigate('/entrar', { state: { email: conta.email, recado: 'Senha trocada. Entre com a nova.' } })} />
      </>
    )
  }
  if (!trocando) return <button type="button" className="botao segundo" onClick={() => setTrocando(true)}>Trocar senha</button>
  return (
    <>
      <TrocarSenha onFechar={() => setTrocando(false)} />
      {cadastro && (
        <button type="button" className="link" onClick={() => esqueciASenha({ email: conta.email }).catch(e => avisar(e.message))}>
          Esqueci a senha atual
        </button>
      )}
    </>
  )
}

function TrocarSenha({ onFechar }) {
  const { conta, trocarSenha } = useConta()
  const { form, enviar, aoDigitar, enviando, campos, erro } = useEnvio(trocarSenha, () => {
    onFechar()
    avisar('Senha trocada. Os outros aparelhos saíram da conta.')
  })
  return (
    <form ref={form} className="formulario" onSubmit={enviar} onInput={aoDigitar} noValidate>
      <Erro>{erro}</Erro>
      {/* Diz ao gerenciador de senhas de qual conta é a senha nova */}
      <input type="text" autoComplete="username" value={conta.email} readOnly hidden />
      <Campo rotulo="Senha atual" name="atual" type="password" autoComplete="current-password" erro={campos.atual} autoFocus />
      <SenhaNova rotulo="Senha nova" nome={conta.nome} email={conta.email} erros={campos} />
      <Botoes enviando={enviando} onCancelar={onFechar}>Trocar a senha</Botoes>
    </form>
  )
}

const Botoes = ({ enviando, onCancelar, children }) => (
  <div className="acoes">
    <button type="submit" className="botao" disabled={enviando}>{enviando ? 'Um momento...' : children}</button>
    <button type="button" className="link" onClick={onCancelar}>Cancelar</button>
  </div>
)

export function Aparelhos() {
  const { conta, comLogin } = useConta()
  const [quantas, setQuantas] = useState(null)
  const [saindo, setSaindo] = useState(false)
  // Trocar a senha ou o e-mail também fecha os outros: a conta muda e a contagem é refeita
  useEffect(() => {
    const controller = new AbortController()
    buscar('/conta/outras-sessoes', controller.signal).then(r => setQuantas(r.quantas)).catch(() => {})
    return () => controller.abort()
  }, [conta])

  async function sairDosOutros() {
    setSaindo(true)
    try {
      const feito = await comLogin(() => chamar('DELETE', '/conta/outras-sessoes'), 'Entre para mudar a sua conta.')
      setQuantas(0)
      avisar(feito.quantas === 1 ? 'O outro aparelho saiu da conta.' : `${feito.quantas} aparelhos saíram da conta.`)
    } catch (e) {
      if (!(e instanceof LoginCancelado)) avisar(e.message)
    }
    setSaindo(false)
  }

  if (quantas === null) return <p>Conferindo...</p>
  if (quantas === 0) return <p>Só este aparelho está na sua conta.</p>
  return (
    <>
      <p>{quantas === 1 ? 'Mais um aparelho ou navegador está' : `Mais ${quantas} aparelhos ou navegadores estão`} na sua conta.</p>
      <button type="button" className="botao segundo" disabled={saindo} onClick={sairDosOutros}>
        {quantas === 1 ? 'Sair do outro aparelho' : 'Sair dos outros aparelhos'}
      </button>
    </>
  )
}

export function Apagar() {
  const navigate = useNavigate()
  const [apagando, setApagando] = useState(false)
  return (
    <>
      <p>A conta e todas as montagens salvas somem de vez.</p>
      <button type="button" className="botao segundo de-perigo" onClick={() => setApagando(true)}>Apagar minha conta</button>
      {apagando && (
        <ApagarConta onFechar={() => setApagando(false)}
          onPronto={() => { avisar('Conta apagada, com todas as montagens.'); navigate('/') }} />
      )}
    </>
  )
}
