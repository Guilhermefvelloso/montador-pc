// O triângulo no canto é o "pino 1", que marca o lado certo de encaixar o processador.
export default function Marca() {
  return (
    <svg className="marca-simbolo" viewBox="0 0 28 28" aria-hidden="true">
      <path className="marca-quadro" d="M1.75 1.75h24.5v24.5H1.75z" />
      <path className="marca-pino" d="M6 22V11l11 11z" />
    </svg>
  )
}
