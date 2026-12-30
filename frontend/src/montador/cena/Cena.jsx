import { AdaptiveDpr, ContactShadows, Environment, Lightformer, OrbitControls } from '@react-three/drei'
import { Canvas, useFrame, useThree } from '@react-three/fiber'
import { Bloom, EffectComposer, ToneMapping, Vignette } from '@react-three/postprocessing'
import { ToneMappingMode } from 'postprocessing'
import { useContext, useEffect, useMemo, useRef } from 'react'
import * as THREE from 'three'
import { movimentoReduzido, useMovimentoReduzido } from '../../componentes/aparencia'
import { useModoLeve } from '../hooks/useModoLeve'
import { espec, estadoDaPeca, numero, TIPOS } from '../tipos'
import Cabo from './Cabos'
import Caixa3D, { CASO } from './Caixa3D'
import { Energia, Leve } from './energia'
import { acender } from './materiais'
import { comprimentoDoVideo, Cooler, Fonte3D, Pente, PlacaDeVideo3D, SsdM2, SsdSata } from './Pecas3D'
import PlacaMae3D, { alturaDaPlaca, CPU, LARGURA, M2, PCIE_Y, quantosSlots, xDoSlot } from './PlacaMae3D'

// Canto de cima à esquerda da placa-mãe dentro do gabinete
const PLACA = [-2.1, 4.55, -0.74]
const naPlaca = (x, y, z = 0) => [PLACA[0] + x, PLACA[1] - y, PLACA[2] + z]

export default function Cena({ montagem, ligado, cor, aberto, onAbrir, estreito, naTela }) {
  const parado = useMovimentoReduzido()
  const { leve, quieto, nivel, aliviar } = useModoLeve()
  const girando = ligado && !parado && !quieto && naTela
  const etiquetas = useRef({})
  const planta = useMemo(() => planejar(montagem), [montagem])
  const vazios = TIPOS.filter(t => planta.lugares[t.id] && !planta.pecas[t.id])
  return (
    <>
      <Canvas key={leve ? 'leve' : 'completo'} shadows={!leve} dpr={leve ? 1 : [1, 1.5]}
        performance={{ min: 0.5, debounce: 250 }} frameloop={girando ? 'always' : 'demand'}
        camera={{ fov: 27, position: [6.6, 4.5, 12.4], near: 1, far: 60 }}
        gl={{ antialias: leve, toneMapping: leve ? THREE.ACESFilmicToneMapping : THREE.NoToneMapping }}>
        <color attach="background" args={['#121316']} />
        <fog attach="fog" args={['#121316', 16, 32]} />
        <Estudio ligado={ligado} cor={cor} leve={leve} />
        {girando && <Vigia key={nivel} onLento={aliviar} />}
        <Energia.Provider value={girando}>
          <Leve.Provider value={leve}>
            <Montagem montagem={montagem} planta={planta} aberto={aberto} onAbrir={onAbrir} />
          </Leve.Provider>
        </Energia.Provider>
        <PosicionarEtiquetas etiquetas={etiquetas} lugares={planta.lugares} />
        <Enquadrar />
        {/* no modo leve, a imagem perde nitidez só enquanto o PC gira */}
        {leve && <AdaptiveDpr />}
        <OrbitControls target={[0, 2.3, 0]} enablePan={false} enabled={!estreito} enableDamping={!leve} regress={leve}
          minDistance={6} maxDistance={18} minPolarAngle={0.9} maxPolarAngle={1.55}
          minAzimuthAngle={-0.5} maxAzimuthAngle={1.25} />
        {!leve && (
          <EffectComposer multisampling={4}>
            <Bloom mipmapBlur intensity={0.75} luminanceThreshold={0.95} luminanceSmoothing={0.15} />
            <ToneMapping mode={ToneMappingMode.ACES_FILMIC} />
            <Vignette offset={0.25} darkness={0.4} />
          </EffectComposer>
        )}
      </Canvas>
      {vazios.map(t => (
        <button key={t.id} type="button" ref={el => { etiquetas.current[t.id] = el }}
          className={`etiqueta ${aberto === t.id ? 'ativa' : ''}`} onClick={() => onAbrir(t.id)}>
          {t.nome}
        </button>
      ))}
    </>
  )
}

// Mede os quadros com o PC ligado. Abaixo de 25 por segundo, desce um degrau.
function Vigia({ onLento }) {
  const conta = useRef({ tempo: -1, quadros: 0 })
  useFrame((_, delta) => {
    const c = conta.current
    if (delta > 1) { // a aba estava escondida
      c.tempo = -1
      c.quadros = 0
      return
    }
    c.tempo += delta // o primeiro segundo fica de fora: é o 3D carregando
    if (c.tempo <= 0) return
    c.quadros += 1
    if (c.tempo < 2) return
    if (c.quadros / c.tempo < 25) onLento()
    c.tempo = 0
    c.quadros = 0
  })
  return null
}

// Leva cada etiqueta para cima do lugar dela, acompanhando a câmera
function PosicionarEtiquetas({ etiquetas, lugares }) {
  const ponto = useMemo(() => new THREE.Vector3(), [])
  useFrame(({ camera, size }) => {
    for (const [id, el] of Object.entries(etiquetas.current)) {
      if (!el) continue
      ponto.set(...(lugares[id].rotulo ?? lugares[id].c)).project(camera)
      const x = (ponto.x + 1) * 0.5 * size.width
      const y = (1 - ponto.y) * 0.5 * size.height
      el.style.transform = `translate(${x}px, ${y}px) translate(-50%, -50%)`
      el.style.visibility = 'visible'
    }
  })
  return null
}

// Afasta a câmera quando a área é estreita, para o gabinete caber inteiro
function Enquadrar() {
  const { camera, size, invalidate } = useThree()
  useEffect(() => {
    const folga = Math.max(1, 1.12 / (size.width / size.height))
    camera.position.set(6.6, 4.5, 12.4).multiplyScalar(folga * 0.93)
    camera.lookAt(0, 2.3, 0)
    camera.updateProjectionMatrix()
    invalidate()
  }, [camera, size, invalidate])
  return null
}

function Estudio({ ligado, cor, leve }) {
  const invalidate = useThree(s => s.invalidate)
  useEffect(() => {
    acender(cor, ligado)
    invalidate()
  }, [cor, ligado, invalidate])

  return (
    <>
      <Environment resolution={256} frames={1}>
        <color attach="background" args={['#0b0c0e']} />
        <Lightformer intensity={5} position={[0, 7, 3]} rotation-x={-Math.PI / 2} scale={[10, 5, 1]} />
        <Lightformer intensity={4.5} position={[-7, 3, 5]} rotation-y={Math.PI / 2.6} scale={[2.2, 8, 1]} />
        <Lightformer intensity={3.6} position={[8, 3, 3]} rotation-y={-Math.PI / 2} scale={[3, 7, 1]} />
        <Lightformer intensity={1.6} position={[0, 2, 9]} rotation-y={Math.PI} scale={[9, 2, 1]} />
      </Environment>
      <directionalLight position={[4, 9, 8]} intensity={ligado ? 2.3 : 3.4} castShadow={!leve}
        shadow-mapSize={[2048, 2048]} shadow-bias={-0.0004} shadow-normalBias={0.02}
        shadow-camera-left={-5} shadow-camera-right={5} shadow-camera-top={6} shadow-camera-bottom={-3} shadow-radius={5} />
      {/* luz branca de dentro, para as peças não sumirem no escuro */}
      <pointLight position={[0.2, 4.5, 0.85]} color="#fff4e6" intensity={ligado ? 5 : 8} distance={7} />
      <pointLight position={[-0.7, 1.55, 0.9]} color="#eaf2ff" intensity={ligado ? 2.5 : 4} distance={6} />
      <pointLight position={[1.1, 3.3, 0.7]} color={cor} intensity={ligado ? 9 : 0} distance={6} />
      <pointLight position={[-1.2, 4.2, 0.8]} color={cor} intensity={ligado ? 4 : 0} distance={5} />
      <pointLight position={[3.4, 2.4, 0.4]} color={cor} intensity={ligado ? 6 : 0} distance={6} />
      <mesh rotation-x={-Math.PI / 2} position-y={-0.16} receiveShadow>
        <circleGeometry args={[30, 64]} />
        <meshStandardMaterial color="#26282c" roughness={0.55} metalness={0.25} />
      </mesh>
      {!leve && <ContactShadows position={[0, -0.15, 0]} scale={9} blur={2.2} opacity={0.75} far={2} frames={1} />}
    </>
  )
}

// Onde cada peça fica: centro (c) e tamanho (t) de cada lugar
function planejar(montagem) {
  const pecas = Object.fromEntries((montagem?.pecas ?? []).map(p => [p.tipo, p]))
  const h = pecas.PLACA_MAE ? alturaDaPlaca(pecas.PLACA_MAE) : 3.05
  const l = pecas.PLACA_DE_VIDEO ? comprimentoDoVideo(pecas.PLACA_DE_VIDEO) : 2.6
  const nvme = espec(pecas.ARMAZENAMENTO, 'Conexão') !== 'SATA'
  const lugares = {
    GABINETE: { c: [0.06, CASO.y / 2, 0], t: [4.75, 5, 2.3], rotulo: [1.6, 4.5, 1.1] },
    PLACA_MAE: { c: naPlaca(LARGURA / 2, h / 2, 0.05), t: [LARGURA, h, 0.12], rotulo: naPlaca(1.2, 2.8, 0.1) },
    PROCESSADOR: { c: naPlaca(...CPU, 0.36), t: [1.06, 1.06, 0.7], rotulo: naPlaca(0.85, 1.1, 0.36) },
    MEMORIA: { c: naPlaca(1.82, 0.98, 0.27), t: [0.46, 1.5, 0.48], rotulo: naPlaca(1.95, 0.55, 0.27) },
    ARMAZENAMENTO: nvme
      ? { c: naPlaca(...M2, 0.06), t: [0.92, 0.27, 0.12] }
      : { c: [1.32, 1.85, -0.75], t: [1.04, 0.74, 0.12] },
    PLACA_DE_VIDEO: { c: naPlaca(l / 2, PCIE_Y + 0.2, 0.72), t: [l + 0.1, 0.56, 1.2] },
    FONTE: { c: [-1.3, 0.6, 0.1], t: [1.66, 0.92, 1.56] },
  }
  return { pecas, lugares, comprimento: l, nvme }
}

function Montagem({ montagem, planta, aberto, onAbrir }) {
  const { pecas, lugares, comprimento, nvme } = planta
  const { PROCESSADOR: cpu, PLACA_MAE: placa, MEMORIA: ram, PLACA_DE_VIDEO: video,
    ARMAZENAMENTO: ssd, FONTE: fonte, GABINETE: gabinete, VENTOINHA: ventoinha } = pecas

  const slots = placa ? quantosSlots(placa) : 4
  const pentes = numero(ram, 'Kit') * (montagem?.kitsDeMemoria ?? 1)
  // Dois pentes em quatro slots vão no 2º e no 4º, como manda o manual
  const ordem = slots === 4 && pentes === 2 ? [1, 3] : Array.from({ length: pentes }, (_, i) => i)

  const area = (tipo, peca, de, desenho) => (
    <Lugar key={tipo} peca={peca} estado={estadoDaPeca(montagem, tipo)} de={de}
      aberto={aberto === tipo} onAbrir={() => onAbrir(tipo)} {...lugares[tipo]}>
      {peca && desenho()}
    </Lugar>
  )

  return (
    <>
      {area('GABINETE', gabinete, [0, 0, 0], () => <Caixa3D peca={gabinete} extras={numero(ventoinha, 'Quantidade')} />)}
      {area('PLACA_MAE', placa, [0, 0, 1.8], () => <group position={PLACA}><PlacaMae3D peca={placa} /></group>)}
      {area('PROCESSADOR', cpu, [0, 0, 1.6], () => <group position={naPlaca(...CPU, 0.05)}><Cooler /></group>)}
      {area('MEMORIA', ram, [0, 0, 1.4], () => ordem.map(i => (
        <group key={i} position={naPlaca(xDoSlot(i, slots), 0.98, 0.1)}><Pente peca={ram} /></group>
      )))}
      {area('ARMAZENAMENTO', ssd, [0, 0, 1.4], () => (nvme
        ? <group position={naPlaca(...M2, 0.04)}><SsdM2 peca={ssd} /></group>
        : <group position={[1.32, 1.85, -0.8]}><SsdSata peca={ssd} /></group>))}
      {area('PLACA_DE_VIDEO', video, [0, 0, 1.9], () => (
        <group position={naPlaca(0, PCIE_Y, 0.06)}><PlacaDeVideo3D peca={video} /></group>
      ))}
      {area('FONTE', fonte, [0, 0, 1.8], () => <group position={[-1.3, 0.6, 0.1]}><Fonte3D peca={fonte} /></group>)}

      {fonte && placa && <CabosDaPlaca />}
      {fonte && video && <CaboDoVideo comprimento={comprimento} />}
    </>
  )
}

const Y = [0, 1, 0]
const X = [1, 0, 0]
const CABO_24 = [naPlaca(2.33, 1.0, 0.12), naPlaca(2.38, 1.0, 0.36), naPlaca(2.62, 1.0, 0.42), naPlaca(2.8, 1.0, 0.16), naPlaca(2.83, 1.0, -0.12)]
const CABO_CPU = [naPlaca(0.62, 0.1, 0.12), naPlaca(0.62, 0.06, 0.3), naPlaca(0.62, -0.1, 0.32), naPlaca(0.62, -0.2, 0.05), naPlaca(0.62, -0.21, -0.1)]

function CabosDaPlaca() {
  return (
    <>
      <Cabo pontos={CABO_24} fios={12} lado={Y} />
      <Cabo pontos={CABO_CPU} fios={4} lado={X} />
    </>
  )
}

function CaboDoVideo({ comprimento }) {
  const pontos = useMemo(() => {
    const x = comprimento * 0.78
    return [naPlaca(x, 2.02, 1.3), naPlaca(x + 0.02, 1.98, 1.45), naPlaca(x + 0.1, 1.8, 1.4), naPlaca(x + 0.2, 1.72, 0.9),
      naPlaca((x + 2.83) / 2 + 0.1, 1.85, 0.3), naPlaca(2.83, 2.1, -0.12)]
  }, [comprimento])
  return <Cabo pontos={pontos} fios={4} lado={X} />
}

const CORES = { aviso: '#ffce5c', erro: '#ff5a4f' }

function Lugar({ peca, estado, de, c, t, aberto, onAbrir, children }) {
  const { gl } = useThree()
  const eventos = {
    onClick: e => { e.stopPropagation(); if (e.delta < 5) onAbrir() },
    onPointerOver: e => { e.stopPropagation(); gl.domElement.style.cursor = 'pointer' },
    onPointerOut: () => { gl.domElement.style.cursor = '' },
  }
  return (
    <group>
      {peca && <group {...eventos}><Encaixar key={peca.codigo} de={de}>{children}</Encaixar></group>}
      {!peca && <Contorno centro={c} tamanho={t} cor={aberto ? '#f2f3f5' : '#767b84'} tracejado />}
      {CORES[estado] && <Contorno centro={[c[0], c[1], c[2] + t[2] / 2]} tamanho={[t[0], t[1], 0]} cor={CORES[estado]} />}
    </group>
  )
}

// A peça chega de fora e assenta no lugar
function Encaixar({ de, children }) {
  const ref = useRef()
  const direto = useContext(Leve) || movimentoReduzido()
  const t = useRef(direto ? 1 : 0)
  useFrame(({ invalidate }, delta) => {
    if (!ref.current || t.current > 1) return
    t.current += Math.min(delta, 0.04) / 0.65
    const falta = (1 - Math.min(t.current, 1)) ** 3
    ref.current.position.set(de[0] * falta, de[1] * falta, de[2] * falta)
    invalidate()
  })
  return <group ref={ref} position={direto ? [0, 0, 0] : de}>{children}</group>
}

function Contorno({ centro, tamanho, cor, tracejado }) {
  const linhas = useMemo(() => {
    const g = new THREE.EdgesGeometry(new THREE.BoxGeometry(...tamanho))
    const m = tracejado
      ? new THREE.LineDashedMaterial({ color: cor, dashSize: 0.09, gapSize: 0.07, transparent: true, opacity: 0.75 })
      : new THREE.LineBasicMaterial({ color: cor, depthTest: false, transparent: true })
    const o = new THREE.LineSegments(g, m)
    o.computeLineDistances()
    o.renderOrder = 6
    o.raycast = () => null
    return o
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [cor, tracejado, ...tamanho])
  return <primitive object={linhas} position={centro} />
}
