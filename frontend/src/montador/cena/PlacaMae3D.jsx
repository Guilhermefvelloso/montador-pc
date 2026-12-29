import { RoundedBox } from '@react-three/drei'
import { useLayoutEffect, useMemo, useRef } from 'react'
import * as THREE from 'three'
import { espec } from '../tipos'
import { adesivo, mat, pcb, sorteio } from './materiais'

// Medidas em decímetros (1 = 100 mm). A origem é o canto de cima à esquerda;
// x cresce para a direita, y para BAIXO e z para fora da placa.
export const LARGURA = 2.44
export const alturaDaPlaca = peca => (espec(peca, 'Tamanho') === 'ATX' ? 3.05 : 2.44)
export const quantosSlots = peca => Number(espec(peca, 'Memória')?.match(/(\d+) slots/)?.[1] ?? 4)
export const xDoSlot = (i, slots) => (slots === 2 ? 1.74 + i * 0.13 : 1.66 + i * 0.105)
export const CPU = [1.03, 1.0]
export const M2 = [1.02, 1.74]
export const PCIE_Y = 2.0

const placas = {}
const materialPcb = atx => (placas[atx] ??= pcb(atx))

export default function PlacaMae3D({ peca }) {
  const h = alturaDaPlaca(peca)
  const atx = h > 2.5
  const slots = quantosSlots(peca)
  const [textoIo, textoChip] = useMemo(() => [
    adesivo([{ texto: peca.nome, tamanho: 62, y: 0.5 }], { largura: 640, altura: 110 }),
    adesivo([{ texto: espec(peca, 'Chipset'), tamanho: 110, y: 0.52 }], { largura: 256, altura: 256, cor: '#1b1c20' }),
  ], [peca])
  const yChip = atx ? 2.48 : 2.12

  return (
    <group>
      <mesh position={[LARGURA / 2, -h / 2, 0]} material={materialPcb(atx)} castShadow receiveShadow>
        <boxGeometry args={[LARGURA, h, 0.02]} />
      </mesh>

      {/* cobertura das portas traseiras */}
      <RoundedBox args={[0.42, 1.5, 0.4]} radius={0.05} smoothness={4} position={[0.23, -0.92, 0.21]} material={mat.aluminioEscuro} castShadow />
      <mesh position={[0.23, -0.92, 0.412]} rotation-z={Math.PI / 2} material={textoIo}>
        <planeGeometry args={[1.25, 0.215]} />
      </mesh>
      <mesh position={[0.41, -0.92, 0.412]} material={mat.rgb}><boxGeometry args={[0.018, 1.3, 0.01]} /></mesh>

      <Dissipador x={1.03} y={0.2} largura={1.02} altura={0.27} />
      <Miudezas h={h} />

      {/* soquete do processador */}
      <mesh position={[CPU[0], -CPU[1], 0.03]} material={mat.aluminio} castShadow><boxGeometry args={[0.62, 0.68, 0.045]} /></mesh>
      <mesh position={[CPU[0], -CPU[1], 0.045]} material={mat.slot}><boxGeometry args={[0.44, 0.44, 0.04]} /></mesh>
      <mesh position={[CPU[0], -CPU[1], 0.066]} material={mat.ouro}><boxGeometry args={[0.36, 0.36, 0.004]} /></mesh>

      {Array.from({ length: slots }, (_, i) => (
        <group key={i} position={[xDoSlot(i, slots), -0.98, 0.055]}>
          <mesh material={i % 2 ? mat.slot : mat.aco} castShadow><boxGeometry args={[0.062, 1.42, 0.09]} /></mesh>
          <mesh material={mat.ouro} position-z={0.044}><boxGeometry args={[0.012, 1.28, 0.004]} /></mesh>
          {[-0.73, 0.73].map(y => (
            <mesh key={y} position={[0, y, 0.04]} material={mat.plastico}><boxGeometry args={[0.055, 0.06, 0.15]} /></mesh>
          ))}
        </group>
      ))}

      {/* conector de 24 pinos e SATA */}
      <mesh position={[2.33, -1.0, 0.07]} material={mat.slot} castShadow><boxGeometry args={[0.11, 0.54, 0.13]} /></mesh>
      {[0, 1].map(i => (
        <mesh key={i} position={[2.36, -1.72 - i * 0.2, 0.06]} material={mat.slot} castShadow><boxGeometry args={[0.16, 0.16, 0.1]} /></mesh>
      ))}
      {/* energia do processador */}
      <mesh position={[0.62, -0.1, 0.07]} material={mat.slot} castShadow><boxGeometry args={[0.2, 0.1, 0.13]} /></mesh>

      {/* slot M.2 */}
      <mesh position={[M2[0] + 0.44, -M2[1], 0.035]} material={mat.slot}><boxGeometry args={[0.07, 0.24, 0.05]} /></mesh>
      <mesh position={[M2[0] - 0.42, -M2[1], 0.03]} rotation-x={Math.PI / 2} material={mat.ouro}><cylinderGeometry args={[0.03, 0.03, 0.04, 20]} /></mesh>

      {/* slots PCIe: o primeiro é reforçado com metal */}
      <SlotPcie y={PCIE_Y} largura={1.06} material={mat.aluminio} />
      <SlotPcie y={2.24} largura={0.28} material={mat.slot} />
      {atx && <SlotPcie y={2.72} largura={1.06} material={mat.slot} />}

      {/* dissipador do chipset */}
      <RoundedBox args={[0.56, 0.52, 0.09]} radius={0.03} smoothness={4} position={[2.0, -yChip, 0.06]} material={mat.aluminioEscuro} castShadow />
      <mesh position={[2.0, -yChip, 0.107]} material={textoChip}><planeGeometry args={[0.4, 0.4]} /></mesh>
      <mesh position={[1.45, -(h - 0.18), 0.03]} rotation-x={Math.PI / 2} material={mat.aluminio}><cylinderGeometry args={[0.1, 0.1, 0.035, 40]} /></mesh>
      <mesh position={[1.1, -(h - 0.05), 0.05]} material={mat.slot}><boxGeometry args={[1.5, 0.05, 0.08]} /></mesh>
    </group>
  )
}

function SlotPcie({ y, largura, material }) {
  return (
    <group position={[0.5 + largura / 2, -y, 0.06]}>
      <mesh material={material} castShadow><boxGeometry args={[largura, 0.085, 0.11]} /></mesh>
      <mesh material={mat.borracha} position-z={0.054}><boxGeometry args={[largura - 0.05, 0.022, 0.006]} /></mesh>
    </group>
  )
}

function Dissipador({ x, y, largura, altura }) {
  const n = 13
  return (
    <group position={[x, -y, 0.02]}>
      <mesh position-z={0.05} material={mat.aluminioEscuro} castShadow><boxGeometry args={[largura, altura, 0.1]} /></mesh>
      {Array.from({ length: n }, (_, i) => (
        <mesh key={i} position={[-largura / 2 + 0.035 + (i * (largura - 0.07)) / (n - 1), 0, 0.17]} material={mat.aluminioEscuro} castShadow>
          <boxGeometry args={[0.042, altura, 0.16]} />
        </mesh>
      ))}
    </group>
  )
}

// Capacitores, bobinas e componentes pequenos, espalhados nas áreas livres
function Miudezas({ h }) {
  const refs = [useRef(), useRef(), useRef()]
  const grupos = useMemo(() => {
    const r = sorteio(97)
    const caps = []
    const bobinas = []
    const chips = []
    for (let i = 0; i < 8; i++) bobinas.push([0.6 + i * 0.123, 0.41, 0.045])
    for (let i = 0; i < 9; i++) caps.push([0.53, 0.5 + i * 0.115, 0.055])
    for (let i = 0; i < 6; i++) caps.push([0.14 + (i % 3) * 0.12, h - 0.5 + Math.floor(i / 3) * 0.13, 0.055])
    for (let i = 0; i < 5; i++) caps.push([1.58 + i * 0.11, 0.16, 0.055])
    for (let i = 0; i < 260; i++) chips.push([0.06 + r() * 2.3, 0.35 + r() * (h - 0.45), 0.017, r() > 0.5])
    return [caps, bobinas, chips]
  }, [h])

  useLayoutEffect(() => {
    const m = new THREE.Object3D()
    grupos.forEach((itens, g) => {
      itens.forEach(([x, y, z, girado], i) => {
        m.position.set(x, -y, z)
        m.rotation.set(g === 0 ? Math.PI / 2 : 0, 0, girado ? Math.PI / 2 : 0)
        m.updateMatrix()
        refs[g].current.setMatrixAt(i, m.matrix)
      })
      refs[g].current.instanceMatrix.needsUpdate = true
    })
  })

  return (
    <>
      <instancedMesh ref={refs[0]} args={[null, null, grupos[0].length]} material={mat.aluminio} castShadow>
        <cylinderGeometry args={[0.036, 0.036, 0.09, 18]} />
      </instancedMesh>
      <instancedMesh ref={refs[1]} args={[null, null, grupos[1].length]} material={mat.aluminioEscuro} castShadow>
        <boxGeometry args={[0.098, 0.098, 0.07]} />
      </instancedMesh>
      <instancedMesh ref={refs[2]} args={[null, null, grupos[2].length]} material={mat.resina}>
        <boxGeometry args={[0.034, 0.017, 0.014]} />
      </instancedMesh>
    </>
  )
}
