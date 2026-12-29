// Desenho pequeno de cada tipo de peça, para a lista.
const DESENHOS = {
  PROCESSADOR: (
    <>
      <path d="M14 5v5M20 5v5M26 5v5M14 30v5M20 30v5M26 30v5M5 14h5M5 20h5M5 26h5M30 14h5M30 20h5M30 26h5" />
      <rect x="10" y="10" width="20" height="20" rx="2" /><rect x="15" y="15" width="10" height="10" rx="1" className="cheio" />
    </>
  ),
  PLACA_MAE: (
    <>
      <rect x="6" y="5" width="28" height="30" rx="2" /><rect x="11" y="10" width="9" height="9" className="cheio" />
      <path d="M25 9v12M29 9v12M11 25h18M11 30h12" />
    </>
  ),
  MEMORIA: (
    <>
      <path d="M4 12h32v14H4z" /><path d="M8 30v-4M13 30v-4M18 30v-4M23 30v-4M28 30v-4M33 30v-4" />
      <path d="M8 16h5v6H8zM17.5 16h5v6h-5zM27 16h5v6h-5z" className="cheio" />
    </>
  ),
  PLACA_DE_VIDEO: (
    <>
      <path d="M4 8v25M4 11h32v16H4M10 27v4h12v-4" /><circle cx="14" cy="19" r="5" /><circle cx="27" cy="19" r="5" />
      <circle cx="14" cy="19" r="1.5" className="cheio" /><circle cx="27" cy="19" r="1.5" className="cheio" />
    </>
  ),
  ARMAZENAMENTO: (
    <>
      <rect x="4" y="14" width="32" height="12" rx="1.5" /><path d="M9 17.5h7v5H9zM19 17.5h7v5h-7z" className="cheio" /><path d="M31 14v12" />
    </>
  ),
  FONTE: (
    <>
      <rect x="5" y="9" width="30" height="22" rx="2" /><circle cx="16" cy="20" r="7.5" /><path d="M16 12.5v15M8.5 20h15M28 15h3M28 20h3M28 25h3" />
    </>
  ),
  VENTOINHA: (
    <>
      <rect x="6" y="6" width="28" height="28" rx="3" /><circle cx="20" cy="20" r="11.5" />
      <path d="M20 17c-1-4 1-7 4-7M23 20c4-1 7 1 7 4M20 23c1 4-1 7-4 7M17 20c-4 1-7-1-7-4" /><circle cx="20" cy="20" r="2.5" className="cheio" />
    </>
  ),
  GABINETE: (
    <>
      <rect x="9" y="4" width="22" height="31" rx="2" /><path d="M12 35v2M28 35v2M14 27h12" /><circle cx="20" cy="15" r="6" />
      <circle cx="20" cy="15" r="1.5" className="cheio" />
    </>
  ),
}

export default function Miniatura({ tipo }) {
  return <svg className="miniatura" viewBox="0 0 40 40" aria-hidden="true">{DESENHOS[tipo]}</svg>
}
