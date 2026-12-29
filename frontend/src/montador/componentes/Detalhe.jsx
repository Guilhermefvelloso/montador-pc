import { useEffect, useRef } from 'react'
import { brl } from '../tipos'
import Foto, { creditoDe, temFotoReal } from './Foto'

// A peça ampliada, com todos os dados e o crédito da foto.
export default function Detalhe({ opcao, escolhida, onEscolher, onFechar }) {
  const ref = useRef(null)
  useEffect(() => ref.current.showModal(), [])

  const { peca, problemas } = opcao
  const credito = creditoDe(peca.codigo)

  return (
    <dialog ref={ref} className="janela detalhe" aria-labelledby="detalhe-nome" onClose={onFechar}
      onClick={e => e.target === ref.current && ref.current.close()}>
      <div className="janela-dentro">
        <figure>
          <div className="moldura"><Foto tipo={peca.tipo} peca={peca} grande /></div>
          <figcaption>
            {credito && <Credito credito={credito} />}
            {!temFotoReal(peca.codigo) && 'Imagem ilustrativa: ainda não temos a foto desta peça.'}
          </figcaption>
        </figure>
        <div className="detalhe-dados">
          <small>{peca.marca}</small>
          <h2 id="detalhe-nome">{peca.nome}</h2>
          <p className="detalhe-preco">{brl(peca.preco)} <small>preço ilustrativo</small></p>
          <dl>
            {peca.especificacoes.map(e => (
              <div key={e.nome}><dt>{e.nome}</dt><dd>{e.valor}</dd></div>
            ))}
          </dl>
          {problemas.map(p => (
            <p key={p.titulo} className={`aviso-peca ${p.nivel}`}><strong>{p.titulo}.</strong> {p.mensagem}</p>
          ))}
          <div className="detalhe-acoes">
            <button type="button" className="botao" onClick={() => { onEscolher(); ref.current.close() }}>
              {escolhida ? 'Remover' : 'Escolher'}
            </button>
            <button type="button" className="botao contorno-botao" onClick={() => ref.current.close()}>Fechar</button>
          </div>
        </div>
      </div>
    </dialog>
  )
}

export function Credito({ credito }) {
  return (
    <>
      Foto de <a href={credito.pagina} target="_blank" rel="noreferrer">{credito.autor}</a>,{' '}
      <a href={credito.licencaUrl} target="_blank" rel="noreferrer">{credito.licenca}</a>, no Wikimedia Commons
    </>
  )
}
