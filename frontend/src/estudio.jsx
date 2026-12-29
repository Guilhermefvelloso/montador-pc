// Página só de desenvolvimento: mostra uma peça sozinha, em fundo transparente.
// O scripts/fotografar.py abre esta página e salva as imagens de public/pecas.
import { Bounds, Environment, Lightformer } from '@react-three/drei'
import { Canvas } from '@react-three/fiber'
import { createRoot } from 'react-dom/client'
import * as THREE from 'three'
import '@fontsource/barlow/600.css'
import '@fontsource/barlow-semi-condensed/500.css'
import '@fontsource/barlow-semi-condensed/700.css'
import { buscar } from './api/http'
import Caixa3D from './montador/cena/Caixa3D'
import { Chip, Fonte3D, Pente, PlacaDeVideo3D, SsdM2, SsdSata } from './montador/cena/Pecas3D'
import PlacaMae3D from './montador/cena/PlacaMae3D'
import Ventoinha from './montador/cena/Ventoinha'
import { espec, numero } from './montador/tipos'

const VISTA = {
  PROCESSADOR: [0.5, -0.75, 1.3], PLACA_MAE: [0.45, -0.35, 1.3], MEMORIA: [1.3, 0.1, 0.75], PLACA_DE_VIDEO: [0.45, -1.15, 1.0],
  ARMAZENAMENTO: [0.35, -0.6, 1.2], FONTE: [0.75, 0.75, 1.1], GABINETE: [0.75, 0.25, 1.2], VENTOINHA: [0.6, 0.3, 1.2],
}

function Peca({ peca }) {
  switch (peca.tipo) {
    case 'PROCESSADOR': return <Chip peca={peca} />
    case 'PLACA_MAE': return <PlacaMae3D peca={peca} />
    case 'MEMORIA': return (
      <group rotation-x={-Math.PI / 2}>
        {Array.from({ length: numero(peca, 'Kit') }, (_, i) => <group key={i} position={[-i * 0.26, i * 0.1, 0]}><Pente peca={peca} /></group>)}
      </group>
    )
    case 'PLACA_DE_VIDEO': return <PlacaDeVideo3D peca={peca} />
    case 'ARMAZENAMENTO': return espec(peca, 'Conexão') === 'NVMe' ? <SsdM2 peca={peca} /> : <SsdSata peca={peca} />
    case 'FONTE': return <Fonte3D peca={peca} />
    case 'VENTOINHA': return <Ventoinha rgb={espec(peca, 'Iluminação') === 'RGB'} />
    default: return <Caixa3D peca={peca} />
  }
}

const codigo = new URLSearchParams(window.location.search).get('peca')
await Promise.all(['500', '700'].map(p => document.fonts.load(`${p} 20px "Barlow Semi Condensed"`)))
const peca = await buscar(`/pecas/${codigo}`)

createRoot(document.getElementById('root')).render(
  <Canvas dpr={1} shadows camera={{ fov: 24, position: VISTA[peca.tipo].map(v => v * 6) }}
    gl={{ alpha: true, antialias: true, toneMapping: THREE.ACESFilmicToneMapping, toneMappingExposure: 1.25 }}>
    <Environment resolution={256} frames={1}>
      <color attach="background" args={['#26282c']} />
      <Lightformer intensity={5} position={[0, 7, 3]} rotation-x={-Math.PI / 2} scale={[10, 6, 1]} />
      <Lightformer intensity={5} position={[-7, 2, 4]} rotation-y={Math.PI / 2.4} scale={[4, 8, 1]} />
      <Lightformer intensity={4} position={[7, 1, 4]} rotation-y={-Math.PI / 2.4} scale={[4, 8, 1]} />
      <Lightformer intensity={3} position={[0, -6, 5]} rotation-x={Math.PI / 2.6} scale={[9, 4, 1]} />
    </Environment>
    <directionalLight position={[4, 6, 8]} intensity={3.2} castShadow shadow-bias={-0.0005} />
    <Bounds fit clip margin={1.3}><Peca peca={peca} /></Bounds>
  </Canvas>,
)
