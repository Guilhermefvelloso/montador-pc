import { useFrame } from '@react-three/fiber'
import { useContext, useRef } from 'react'
import * as THREE from 'three'
import { Energia } from './energia'
import { mat } from './materiais'

// Tudo modelado para uma ventoinha de tamanho 1; o componente aumenta com "scale".

const moldura = (() => {
  const l = 0.5
  const canto = 0.09
  const f = new THREE.Shape()
  f.moveTo(-l + canto, -l)
  f.lineTo(l - canto, -l).quadraticCurveTo(l, -l, l, -l + canto)
  f.lineTo(l, l - canto).quadraticCurveTo(l, l, l - canto, l)
  f.lineTo(-l + canto, l).quadraticCurveTo(-l, l, -l, l - canto)
  f.lineTo(-l, -l + canto).quadraticCurveTo(-l, -l, -l + canto, -l)
  f.holes.push(new THREE.Path().absarc(0, 0, 0.462, 0, Math.PI * 2, true))
  for (const [x, y] of [[-1, -1], [1, -1], [1, 1], [-1, 1]]) {
    f.holes.push(new THREE.Path().absarc(x * 0.435, y * 0.435, 0.022, 0, Math.PI * 2, true))
  }
  return new THREE.ExtrudeGeometry(f, {
    depth: 0.19, bevelEnabled: true, bevelSize: 0.007, bevelThickness: 0.007, bevelSegments: 2, curveSegments: 48,
  }).translate(0, 0, -0.095)
})()

const aroRedondo = new THREE.LatheGeometry(
  [[0.462, -0.1], [0.5, -0.1], [0.5, 0.09], [0.49, 0.1], [0.465, 0.1], [0.462, 0.09], [0.462, -0.1]]
    .map(p => new THREE.Vector2(...p)), 64).rotateX(Math.PI / 2)

// Pá curva e torcida, como as de verdade
const pa = (() => {
  const [nr, na] = [12, 8]
  const g = new THREE.PlaneGeometry(1, 1, na, nr)
  const p = g.attributes.position
  for (let i = 0; i < p.count; i++) {
    const [u, v] = [p.getX(i) + 0.5, p.getY(i) + 0.5]
    const raio = 0.15 + v * 0.295
    const angulo = v * v * 0.5 + (u - 0.5) * (0.78 - v * 0.12)
    const altura = (u - 0.5) * (0.17 - v * 0.05) + Math.sin(u * Math.PI) * 0.018
    p.setXYZ(i, Math.cos(angulo) * raio, Math.sin(angulo) * raio, altura)
  }
  g.computeVertexNormals()
  return g
})()

const cubo = new THREE.CylinderGeometry(0.16, 0.165, 0.15, 40).rotateX(Math.PI / 2)
const tampa = new THREE.CylinderGeometry(0.115, 0.115, 0.004, 40).rotateX(Math.PI / 2)
const anel = new THREE.TorusGeometry(0.474, 0.0105, 12, 72)
const braco = new THREE.BoxGeometry(0.33, 0.03, 0.02)

const VELOCIDADE = 11 // radianos por segundo

export default function Ventoinha({ tamanho = 1.2, redonda = false, rgb = true, pas = 9, ...props }) {
  const helice = useRef()
  const ligado = useContext(Energia)

  const giro = useRef(0)

  // Como as de verdade, ela pega velocidade aos poucos
  useFrame((_, delta) => {
    if (!ligado || !helice.current) return
    const tempo = Math.min(delta, 0.05)
    giro.current += (VELOCIDADE - giro.current) * Math.min(1, tempo * 1.6)
    helice.current.rotation.z -= tempo * giro.current
  })

  return (
    <group {...props} scale={tamanho}>
      <mesh geometry={redonda ? aroRedondo : moldura} material={mat.plastico} castShadow receiveShadow />
      {rgb && <mesh geometry={anel} material={mat.rgb} position-z={0.1} />}
      <group ref={helice}>
        {Array.from({ length: pas }, (_, i) => (
          <mesh key={i} geometry={pa} material={mat.pa} rotation-z={(i * Math.PI * 2) / pas} castShadow />
        ))}
        <mesh geometry={cubo} material={mat.plastico} />
        <mesh geometry={tampa} material={mat.aluminioEscuro} position-z={0.076} />
      </group>
      {[0, 1, 2, 3].map(i => (
        <mesh key={i} geometry={braco} material={mat.plastico}
          position={[Math.cos(i * 1.57 + 0.4) * 0.3, Math.sin(i * 1.57 + 0.4) * 0.3, -0.085]} rotation-z={i * 1.57 + 0.4} />
      ))}
    </group>
  )
}
