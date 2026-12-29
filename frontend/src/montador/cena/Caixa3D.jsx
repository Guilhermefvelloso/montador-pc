import { RoundedBox } from '@react-three/drei'
import { numero } from '../tipos'
import { mat } from './materiais'
import Ventoinha from './Ventoinha'

// O gabinete: traseira em -x, frente em +x e a lateral de vidro em +z.
export const CASO = { x: 2.25, y: 4.9, z: 1.1 }
const { x: X, y: Y, z: Z } = CASO

export default function Caixa3D({ peca, extras = 0, vidro = true }) {
  const total = numero(peca, 'Ventoinhas') + extras
  const frontais = Math.max(0, Math.min(total - 1, 3))
  return (
    <group>
      {/* chapas: fundo, base, teto e traseira */}
      <Chapa args={[2 * X, Y, 0.03]} position={[0, Y / 2, -0.82]} />
      <Chapa args={[2 * X, Y, 0.03]} position={[0, Y / 2, -Z]} />
      <Chapa args={[2 * X, 0.05, 2 * Z]} position={[0, 0.03, 0]} />
      <Chapa args={[0.04, Y, 2 * Z]} position={[-X, Y / 2, 0]} />
      <Chapa args={[2 * X, 0.05, 0.42]} position={[0, Y - 0.03, -0.9]} />
      <Chapa args={[2 * X, 0.05, 0.3]} position={[0, Y - 0.03, 0.96]} />
      <mesh position={[0, Y - 0.02, 0.06]} rotation-x={-Math.PI / 2} material={mat.tela}><planeGeometry args={[2 * X, 1.6]} /></mesh>

      {/* colunas arredondadas dos cantos */}
      {[[-X + 0.05, Z - 0.05], [X - 0.05, Z - 0.05], [X - 0.05, -Z + 0.05], [-X + 0.05, -Z + 0.05]].map(([x, z]) => (
        <RoundedBox key={`${x}${z}`} args={[0.12, Y, 0.12]} radius={0.04} smoothness={4} position={[x, Y / 2, z]} material={mat.aco} castShadow />
      ))}

      {/* frente telada, com moldura */}
      <mesh position={[X + 0.13, Y / 2, 0]} rotation-y={Math.PI / 2} material={mat.tela} castShadow><planeGeometry args={[2 * Z - 0.12, Y - 0.12]} /></mesh>
      {[-Z + 0.04, Z - 0.04].map(z => (
        <RoundedBox key={z} args={[0.2, Y, 0.09]} radius={0.035} smoothness={4} position={[X + 0.06, Y / 2, z]} material={mat.plastico} castShadow />
      ))}
      {[0.05, Y - 0.05].map(y => (
        <RoundedBox key={y} args={[0.2, 0.1, 2 * Z]} radius={0.035} smoothness={4} position={[X + 0.06, y, 0]} material={mat.plastico} castShadow />
      ))}

      {/* cobertura da fonte, aberta atrás para ela aparecer */}
      <Chapa args={[2 * X - 0.1, 0.03, 1.8]} position={[0, 1.18, 0.1]} />
      <Chapa args={[2.55, 1.1, 0.03]} position={[0.93, 0.62, 1.0]} />
      <mesh position={[0, 1.19, 1.005]} material={mat.rgb}><boxGeometry args={[2 * X - 0.12, 0.022, 0.02]} /></mesh>
      {Array.from({ length: 12 }, (_, i) => (
        <mesh key={i} position={[0.95 + i * 0.085, 0.62, 1.017]} rotation-z={-0.35} material={mat.borracha}><boxGeometry args={[0.032, 0.5, 0.004]} /></mesh>
      ))}

      {/* passagens de cabo com borracha */}
      {[3.55, 2.35].map(y => (
        <RoundedBox key={y} args={[0.2, 0.8, 0.03]} radius={0.014} smoothness={3} position={[0.72, y, -0.8]} material={mat.borracha} />
      ))}

      {total > 0 && <Ventoinha position={[-X + 0.17, 3.85, 0.32]} rotation-y={Math.PI / 2} />}
      {Array.from({ length: frontais }, (_, i) => (
        <Ventoinha key={i} position={[X - 0.16, 4.2 - i * 1.2, 0.12]} rotation-y={-Math.PI / 2} />
      ))}
      {/* a luz da frente aparece pela tela */}
      {Array.from({ length: frontais }, (_, i) => (
        <mesh key={i} position={[X - 0.02, 4.2 - i * 1.2, 0.12]} rotation-y={Math.PI / 2} material={mat.rgb}><torusGeometry args={[0.55, 0.014, 10, 64]} /></mesh>
      ))}

      {[[-1.75, -0.7], [1.75, -0.7], [-1.75, 0.7], [1.75, 0.7]].map(([x, z]) => (
        <mesh key={`${x}${z}`} position={[x, -0.07, z]} material={mat.borracha} castShadow><cylinderGeometry args={[0.17, 0.14, 0.16, 32]} /></mesh>
      ))}

      {vidro && (
        <mesh position={[0, Y / 2, Z + 0.01]} material={mat.vidro} renderOrder={5} raycast={() => null}>
          <boxGeometry args={[2 * X, Y - 0.04, 0.03]} />
        </mesh>
      )}
      {vidro && [[-X + 0.13, 0.15], [X - 0.13, 0.15], [-X + 0.13, Y - 0.15], [X - 0.13, Y - 0.15]].map(([x, y]) => (
        <mesh key={`${x}${y}`} position={[x, y, Z + 0.05]} rotation-x={Math.PI / 2} material={mat.aluminioEscuro}><cylinderGeometry args={[0.055, 0.055, 0.07, 32]} /></mesh>
      ))}
    </group>
  )
}

function Chapa({ args, ...props }) {
  return <mesh {...props} material={mat.aco} castShadow receiveShadow><boxGeometry args={args} /></mesh>
}
