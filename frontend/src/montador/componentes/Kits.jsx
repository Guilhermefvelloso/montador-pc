export default function Kits({ kits, onKits }) {
  return (
    <div className="kits" role="group" aria-label="Quantidade de kits">
      <button type="button" aria-label="Menos um kit" disabled={kits <= 1} onClick={() => onKits(kits - 1)}>−</button>
      <output>{kits === 1 ? '1 kit' : `${kits} kits`}</output>
      <button type="button" aria-label="Mais um kit" disabled={kits >= 4} onClick={() => onKits(kits + 1)}>+</button>
    </div>
  )
}
