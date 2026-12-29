import { useMemo } from 'react'
import * as THREE from 'three'
import { mat } from './materiais'

// Um feixe de fios lado a lado que segue os mesmos pontos.
export default function Cabo({ pontos, fios, lado }) {
  const geometrias = useMemo(() => Array.from({ length: fios }, (_, i) => {
    const d = (i - (fios - 1) / 2) * 0.042
    // O meio do feixe abre um pouco, como cabo de verdade
    const curva = new THREE.CatmullRomCurve3(pontos.map((p, n) => {
      const abre = n > 0 && n < pontos.length - 1 ? 1.12 : 1
      return new THREE.Vector3(...p).addScaledVector(new THREE.Vector3(...lado), d * abre)
    }))
    return new THREE.TubeGeometry(curva, 40, 0.02, 8)
  }), [pontos, fios, lado])
  return geometrias.map((g, i) => <mesh key={i} geometry={g} material={mat.cabo} castShadow />)
}
