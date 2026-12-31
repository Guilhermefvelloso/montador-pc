import { useEffect, useRef, useState } from 'react'
import { movimentoReduzido } from '../componentes/aparencia'
import { semErroDe } from '../componentes/semErroDe'
import { useConta } from './conta'
import CampoDoCodigo from './CampoDoCodigo'
import SenhaNova from './SenhaNova'

const DURACAO_DO_CERTO = 560 // as seis casas ficando verdes
const SAIDA = { CADASTRO: 'Trocar e-mail', LOGIN: 'Voltar', SENHA: 'Trocar e-mail', EMAIL: 'Cancelar' }

// A tela do código. Na senha esquecida, a senha nova vai junto com ele.
export default function FormularioDoCodigo({ onPronto, onVoltar, onSenhaTrocada }) {
  const { codigo, confirmarCodigo, confirmarEmailNovo, trocarSenhaEsquecida, reenviarCodigo } = useConta()
  const [numeros, setNumeros] = useState('')
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)
  const [recado, setRecado] = useState('')
  const [certo, setCerto] = useState(false)
  const form = useRef(null)
  const deSenha = codigo.para === 'SENHA'
  const campos = erro?.campos ?? {}

  function acertou() {
    setCerto(true)
    return new Promise(seguir => setTimeout(seguir, movimentoReduzido() ? 0 : DURACAO_DO_CERTO))
  }

  async function enviar(e) {
    e.preventDefault()
    const { senha, repetida } = Object.fromEntries(new FormData(form.current))
    if (deSenha && senha !== repetida) {
      setErro({ campos: { repetida: 'As duas senhas precisam ser iguais.' } })
      form.current.elements.repetida.focus()
      return
    }
    setEnviando(true)
    setErro(null)
    setRecado('')
    try {
      if (deSenha) {
        await trocarSenhaEsquecida(numeros, senha, acertou)
        onSenhaTrocada()
      } else {
        await (codigo.para === 'EMAIL' ? confirmarEmailNovo : confirmarCodigo)(numeros, acertou)
        onPronto()
      }
    } catch (falha) {
      setErro(falha)
      setEnviando(false)
      const comErro = Object.keys(falha.campos ?? {})[0] ?? 'codigo'
      if (comErro === 'codigo') setNumeros('')
      form.current?.elements[comErro]?.focus()
    }
  }

  async function reenviar() {
    setErro(null)
    setRecado('')
    try {
      await reenviarCodigo()
      setNumeros('')
      setRecado('Mandamos outro código. O anterior não vale mais.')
      form.current?.elements.codigo.focus()
    } catch (falha) {
      setErro(falha)
    }
  }

  return (
    <form ref={form} className="formulario" onSubmit={enviar} noValidate
      onInput={({ target: { name } }) => setErro(atual => semErroDe(atual, name))}>
      {erro && Object.keys(campos).length === 0 && <p className="faixa erro" role="alert">{erro.message}</p>}
      <p className={recado ? 'faixa certo' : 'so-leitor'} role="status">{recado}</p>
      <CampoDoCodigo erro={campos.codigo} valor={numeros} certo={certo} onMudar={setNumeros} />
      {deSenha && <SenhaNova rotulo="Senha nova" erros={campos} />}
      <button type="submit" className="botao" disabled={enviando}>
        {certo ? 'Código certo' : enviando ? 'Um momento...' : deSenha ? 'Trocar a senha' : 'Confirmar'}
      </button>
      <div className="codigo-saidas">
        <Reenviar liberadoEm={codigo.liberadoEm} onReenviar={reenviar} />
        <button type="button" className="link" onClick={onVoltar}>{SAIDA[codigo.para]}</button>
      </div>
    </form>
  )
}

function Reenviar({ liberadoEm, onReenviar }) {
  const [agora, setAgora] = useState(Date.now)
  const [enviando, setEnviando] = useState(false)
  const faltam = Math.max(0, Math.ceil((liberadoEm - agora) / 1000))
  useEffect(() => {
    if (liberadoEm <= Date.now()) return
    const relogio = setInterval(() => {
      setAgora(Date.now())
      if (liberadoEm <= Date.now()) clearInterval(relogio)
    }, 500)
    return () => clearInterval(relogio)
  }, [liberadoEm])

  if (faltam > 0) return <span className="codigo-espera">Reenviar em {faltam} s</span>
  return (
    <button type="button" className="link" disabled={enviando}
      onClick={() => { setEnviando(true); onReenviar().finally(() => { setAgora(Date.now()); setEnviando(false) }) }}>
      {enviando ? 'Enviando...' : 'Reenviar código'}
    </button>
  )
}
