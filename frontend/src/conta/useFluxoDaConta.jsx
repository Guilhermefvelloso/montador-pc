import { useState } from 'react'
import { useConta } from './conta'
import FormularioDaConta from './FormularioDaConta'
import FormularioDoCodigo from './FormularioDoCodigo'

const TITULOS = { entrar: 'Entrar', criar: 'Criar conta', esqueci: 'Esqueci minha senha' }

// Os passos de entrar, criar conta e recuperar a senha. Serve para a página e para a janela, e cada uma
// põe o título e o texto do jeito dela. O código em andamento vem do servidor: recarregar não perde o passo.
export function useFluxoDaConta({ primeira, email = '', onTelaMudou, onPronto }) {
  const { codigo, cadastro, desistirDoCodigo } = useConta()
  const [tela, setTela] = useState(primeira)
  const [digitado, setDigitado] = useState({ nome: '', email })
  const [recado, setRecado] = useState('')

  function mudarTela(nova, dados = digitado, aviso = '') {
    setDigitado(dados)
    setRecado(aviso)
    if (nova === 'codigo') return
    setTela(nova)
    onTelaMudou?.(nova, dados.email)
  }

  if (codigo && codigo.para !== 'EMAIL') {
    const antes = { CADASTRO: 'criar', LOGIN: 'entrar', SENHA: 'esqueci' }[codigo.para]
    return {
      titulo: codigo.para === 'SENHA' ? 'Escolha uma senha nova' : 'Confirme o seu e-mail',
      texto: {
        CADASTRO: <>Mandamos um código para <strong>{codigo.email}</strong>. A conta é criada quando você digitar o código aqui.</>,
        LOGIN: <>Falta confirmar que este e-mail é seu, só desta vez. Mandamos um código para <strong>{codigo.email}</strong>.</>,
        SENHA: <>Mandamos um e-mail para <strong>{codigo.email}</strong>. Se ele tiver uma conta, o código está lá.</>,
      }[codigo.para],
      corpo: (
        <FormularioDoCodigo onPronto={onPronto}
          onVoltar={() => { desistirDoCodigo().catch(() => {}); mudarTela(antes) }}
          onSenhaTrocada={() => mudarTela('entrar', digitado, 'Senha trocada. Entre com a nova.')} />
      ),
    }
  }

  if (cadastro === false && tela !== 'entrar') {
    return {
      titulo: TITULOS[tela],
      texto: null,
      corpo: (
        <div className="formulario">
          <p className="faixa aviso">{tela === 'criar' ? 'Criar conta' : 'Recuperar a senha'} está indisponível no momento. Montar e ver peças continua funcionando.</p>
          <button type="button" className="link" onClick={() => mudarTela('entrar')}>Já tenho conta e sei a senha</button>
        </div>
      ),
    }
  }

  return {
    titulo: TITULOS[tela],
    texto: tela === 'esqueci' ? 'Diga o e-mail da conta. Mandamos um código para você escolher uma senha nova.' : null,
    corpo: <FormularioDaConta key={tela} tela={tela} inicial={digitado} recado={recado} onMudarTela={mudarTela} onPronto={onPronto} />,
  }
}
