import { RoundedBox } from '@react-three/drei'
import { useMemo } from 'react'
import { espec, numero } from '../tipos'
import { adesivo, mat } from './materiais'
import Ventoinha from './Ventoinha'

// O processador solto, como na caixa (na montagem ele fica embaixo do cooler)
export function Chip({ peca }) {
  const amd = peca.marca === 'AMD'
  const texto = useMemo(() => adesivo([
    { texto: peca.marca, tamanho: 58, y: 0.26 },
    { texto: peca.nome, tamanho: 66, y: 0.52 },
    { texto: espec(peca, 'Soquete'), tamanho: 38, y: 0.76, peso: 500 },
  ], { largura: 512, altura: 512, cor: '#3a3d43' }), [peca])
  return (
    <group>
      <mesh material={mat.verde} castShadow><boxGeometry args={[amd ? 0.4 : 0.375, amd ? 0.4 : 0.45, 0.014]} /></mesh>
      <RoundedBox args={[amd ? 0.34 : 0.3, amd ? 0.34 : 0.36, 0.034]} radius={0.012} smoothness={4} position-z={0.022} material={mat.aluminio} castShadow />
      <mesh position-z={0.0395} material={texto}><planeGeometry args={[0.29, 0.29]} /></mesh>
      <mesh position={[-0.17, -0.17, 0.008]} material={mat.ouro}><boxGeometry args={[0.02, 0.02, 0.002]} /></mesh>
    </group>
  )
}

export function Cooler() {
  const n = 44
  return (
    <group>
      <mesh position-z={0.04} rotation-x={Math.PI / 2} material={mat.cobre}><cylinderGeometry args={[0.2, 0.2, 0.06, 40]} /></mesh>
      {Array.from({ length: n }, (_, i) => {
        const a = (i / n) * Math.PI * 2
        return (
          <mesh key={i} position={[Math.cos(a) * 0.31, Math.sin(a) * 0.31, 0.27]} rotation-z={a} material={mat.aletas} castShadow>
            <boxGeometry args={[0.32, 0.013, 0.4]} />
          </mesh>
        )
      })}
      <Ventoinha redonda tamanho={1.02} pas={7} position-z={0.56} />
    </group>
  )
}

export function Pente({ peca }) {
  const texto = useMemo(() => adesivo([
    { texto: `${espec(peca, 'Tipo')}  ${espec(peca, 'Velocidade')}`, tamanho: 74, y: 0.5 },
  ], { largura: 768, altura: 128 }), [peca])
  return (
    <group>
      <mesh position-z={0.1} material={mat.verde}><boxGeometry args={[0.013, 1.33, 0.2]} /></mesh>
      <mesh position-z={0.012} material={mat.ouro}><boxGeometry args={[0.015, 1.26, 0.03]} /></mesh>
      <RoundedBox args={[0.07, 1.34, 0.29]} radius={0.012} smoothness={3} position-z={0.2} material={mat.aluminioEscuro} castShadow />
      {[-0.52, -0.44, 0.44, 0.52].map(y => (
        <mesh key={y} position={[0, y, 0.2]} material={mat.aco}><boxGeometry args={[0.076, 0.022, 0.24]} /></mesh>
      ))}
      <RoundedBox args={[0.055, 1.3, 0.075]} radius={0.02} smoothness={4} position-z={0.375} material={mat.rgb} />
      <mesh position={[0.0365, 0, 0.21]} rotation={[Math.PI / 2, Math.PI / 2, 0]} material={texto}><planeGeometry args={[0.8, 0.133]} /></mesh>
    </group>
  )
}

export const comprimentoDoVideo = peca => numero(peca, 'Comprimento') / 100

// Origem no encaixe PCIe, junto à traseira; as ventoinhas ficam embaixo
export function PlacaDeVideo3D({ peca }) {
  const l = comprimentoDoVideo(peca)
  const fans = l >= 3 ? 3 : 2
  const passo = (l - 0.12) / fans
  const [lateral, costas] = useMemo(() => [
    adesivo([{ texto: peca.nome, tamanho: 92, y: 0.52 }], { largura: 1024, altura: 128 }),
    adesivo([{ texto: peca.nome, tamanho: 130, y: 0.5 }], { largura: 1280, altura: 220, cor: '#aeb3bb' }),
  ], [peca])
  return (
    <group>
      {/* placa e contatos */}
      <mesh position={[l / 2, 0, 0.62]} material={mat.resina}><boxGeometry args={[l - 0.06, 0.016, 1.06]} /></mesh>
      <mesh position={[1.0, 0, 0.07]} material={mat.ouro}><boxGeometry args={[0.85, 0.018, 0.07]} /></mesh>
      {/* chapa de cima */}
      <RoundedBox args={[l, 0.022, 1.1]} radius={0.01} smoothness={2} position={[l / 2, 0.035, 0.66]} material={mat.aluminioEscuro} castShadow />
      <mesh position={[l / 2, 0.048, 0.7]} rotation-x={-Math.PI / 2} material={costas}><planeGeometry args={[1.7, 0.29]} /></mesh>
      {/* aletas aparecendo entre a chapa e a carcaça */}
      {Array.from({ length: Math.floor(l / 0.045) }, (_, i) => (
        <mesh key={i} position={[0.05 + i * 0.045, -0.09, 0.66]} material={mat.aletas}><boxGeometry args={[0.012, 0.17, 1.04]} /></mesh>
      ))}
      {/* carcaça */}
      <RoundedBox args={[l, 0.27, 1.13]} radius={0.045} smoothness={4} position={[l / 2, -0.3, 0.67]} material={mat.plastico} castShadow />
      <mesh position={[l / 2, -0.29, 1.238]} material={mat.aluminioEscuro}><boxGeometry args={[l * 0.9, 0.15, 0.008]} /></mesh>
      <mesh position={[l * 0.36, -0.29, 1.244]} material={lateral}><planeGeometry args={[1.12, 0.14]} /></mesh>
      <mesh position={[l / 2, -0.185, 1.225]} material={mat.rgb}><boxGeometry args={[l * 0.92, 0.018, 0.03]} /></mesh>
      {Array.from({ length: fans }, (_, i) => (
        <Ventoinha key={i} redonda rgb={false} tamanho={Math.min(passo * 0.96, 1.02)}
          position={[0.06 + passo * (i + 0.5), -0.4, 0.67]} rotation-x={Math.PI / 2} />
      ))}
      {/* chapinha da traseira e conector de energia */}
      <mesh position={[-0.03, -0.2, 0.6]} material={mat.aluminio} castShadow><boxGeometry args={[0.016, 0.5, 1.2]} /></mesh>
      <mesh position={[l * 0.78, -0.08, 1.19]} material={mat.slot}><boxGeometry args={[0.24, 0.13, 0.13]} /></mesh>
    </group>
  )
}

export function SsdM2({ peca }) {
  const texto = useMemo(() => adesivo([{ texto: peca.nome, tamanho: 84, y: 0.52 }], { largura: 768, altura: 160 }), [peca])
  return (
    <group>
      <mesh position-z={0.01} material={mat.resina}><boxGeometry args={[0.8, 0.22, 0.012]} /></mesh>
      <mesh position={[0.405, 0, 0.01]} material={mat.ouro}><boxGeometry args={[0.03, 0.19, 0.013]} /></mesh>
      <RoundedBox args={[0.76, 0.23, 0.055]} radius={0.012} smoothness={3} position-z={0.046} material={mat.aluminioEscuro} castShadow />
      {[-0.095, 0.095].map(y => (
        <mesh key={y} position={[0, y, 0.076]} material={mat.aluminio}><boxGeometry args={[0.72, 0.012, 0.006]} /></mesh>
      ))}
      <mesh position-z={0.0745} material={texto}><planeGeometry args={[0.66, 0.138]} /></mesh>
    </group>
  )
}

export function SsdSata({ peca }) {
  const texto = useMemo(() => adesivo([
    { texto: peca.marca, tamanho: 60, y: 0.3, peso: 500 },
    { texto: peca.nome, tamanho: 100, y: 0.58 },
  ], { largura: 768, altura: 512, fundo: '#2c2f35' }), [peca])
  return (
    <group>
      <RoundedBox args={[1.0, 0.7, 0.07]} radius={0.02} smoothness={3} position-z={0.035} material={mat.aluminioEscuro} castShadow />
      <mesh position-z={0.0715} material={texto}><planeGeometry args={[0.86, 0.573]} /></mesh>
      {[[-0.45, -0.3], [0.45, -0.3], [-0.45, 0.3], [0.45, 0.3]].map(([x, y]) => (
        <mesh key={`${x}${y}`} position={[x, y, 0.071]} rotation-x={Math.PI / 2} material={mat.aluminio}><cylinderGeometry args={[0.018, 0.018, 0.006, 16]} /></mesh>
      ))}
    </group>
  )
}

export function Fonte3D({ peca }) {
  const texto = useMemo(() => adesivo([
    { texto: peca.nome, tamanho: 78, y: 0.2 },
    { texto: espec(peca, 'Potência'), tamanho: 190, y: 0.54 },
    { texto: espec(peca, 'Selo'), tamanho: 50, y: 0.85, peso: 500 },
  ], { largura: 896, altura: 480, fundo: '#1f2125' }), [peca])
  return (
    <group>
      <RoundedBox args={[1.6, 0.86, 1.5]} radius={0.02} smoothness={3} material={mat.aco} castShadow />
      <mesh position-z={0.752} material={texto}><planeGeometry args={[1.38, 0.74]} /></mesh>
      <Ventoinha redonda rgb={false} tamanho={1.24} position={[0, 0.38, 0]} rotation-x={-Math.PI / 2} />
    </group>
  )
}
