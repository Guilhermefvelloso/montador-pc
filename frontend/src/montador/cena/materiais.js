import * as THREE from 'three'

// Materiais e texturas do 3D. As texturas são desenhadas em canvas: nada é baixado.

function textura(largura, altura, desenhar, { cor = true, repetir } = {}) {
  const canvas = document.createElement('canvas')
  canvas.width = largura
  canvas.height = altura
  desenhar(canvas.getContext('2d'), largura, altura)
  const t = new THREE.CanvasTexture(canvas)
  if (cor) t.colorSpace = THREE.SRGBColorSpace
  if (repetir) {
    t.wrapS = t.wrapT = THREE.RepeatWrapping
    t.repeat.set(...repetir)
  }
  t.anisotropy = 8
  return t
}

// Sorteio que dá sempre o mesmo resultado, para a placa não mudar a cada visita
export function sorteio(semente) {
  let s = semente
  return () => {
    s = (s * 16807) % 2147483647
    return s / 2147483647
  }
}

const granulado = textura(256, 256, (c, w, h) => {
  const r = sorteio(7)
  const img = c.createImageData(w, h)
  for (let i = 0; i < img.data.length; i += 4) {
    img.data[i] = img.data[i + 1] = img.data[i + 2] = 105 + r() * 90
    img.data[i + 3] = 255
  }
  c.putImageData(img, 0, 0)
}, { cor: false, repetir: [5, 5] })

const escovado = textura(256, 256, (c, w, h) => {
  const r = sorteio(11)
  for (let y = 0; y < h; y++) {
    const v = 120 + r() * 80
    c.fillStyle = `rgb(${v},${v},${v})`
    c.fillRect(0, y, w, 1)
  }
}, { cor: false, repetir: [1, 2] })

const furos = textura(64, 64, (c, w, h) => {
  c.fillStyle = '#fff'
  c.fillRect(0, 0, w, h)
  c.fillStyle = '#000'
  for (const [x, y] of [[16, 16], [48, 48]]) {
    c.beginPath()
    c.arc(x, y, 12.5, 0, 7)
    c.fill()
  }
}, { cor: false, repetir: [17, 40] })

const padrao = (props) => new THREE.MeshStandardMaterial(props)

export const mat = {
  aco: padrao({ color: '#33353a', metalness: 0.5, roughness: 0.5, bumpMap: granulado, bumpScale: 0.25 }),
  plastico: padrao({ color: '#24262a', roughness: 0.42, bumpMap: granulado, bumpScale: 0.15 }),
  borracha: padrao({ color: '#0d0e10', roughness: 0.9 }),
  pa: padrao({ color: '#474a51', roughness: 0.28, side: THREE.DoubleSide }),
  aluminio: padrao({ color: '#c3c7ce', metalness: 1, roughness: 0.3, bumpMap: escovado, bumpScale: 0.15 }),
  aluminioEscuro: padrao({ color: '#80858f', metalness: 1, roughness: 0.38, bumpMap: escovado, bumpScale: 0.2 }),
  aletas: padrao({ color: '#a9adb5', metalness: 1, roughness: 0.42 }),
  cobre: padrao({ color: '#c47e4b', metalness: 1, roughness: 0.3 }),
  ouro: padrao({ color: '#e0b356', metalness: 1, roughness: 0.32 }),
  slot: padrao({ color: '#0f1013', roughness: 0.42 }),
  resina: padrao({ color: '#101114', roughness: 0.3 }),
  verde: padrao({ color: '#1d4a35', roughness: 0.5 }),
  cabo: padrao({ color: '#2c2e33', roughness: 0.8, bumpMap: granulado, bumpScale: 0.6 }),
  tela: padrao({ color: '#2c2e32', metalness: 0.5, roughness: 0.55, alphaMap: furos, transparent: true, side: THREE.DoubleSide }),
  vidro: new THREE.MeshPhysicalMaterial({
    color: '#aab4bd', transparent: true, opacity: 0.03, roughness: 0.02, metalness: 0,
    clearcoat: 1, clearcoatRoughness: 0.02, envMapIntensity: 0.45, depthWrite: false,
  }),
  // Difusor de luz: leitoso quando apagado; Cena.jsx muda a cor e o brilho
  rgb: padrao({ color: '#c9ccd2', roughness: 0.45 }),
}

export function acender(cor, ligado) {
  mat.rgb.color.set(ligado ? '#111' : '#c9ccd2')
  mat.rgb.emissive.set(cor)
  mat.rgb.emissiveIntensity = ligado ? 2.1 : 0
}

// Placa de circuito: trilhas em 45 graus, furos e serigrafia
export const pcb = (atx) => {
  const [w, h] = [1024, atx ? 1280 : 1024]
  const desenho = textura(w, h, (c) => {
    const r = sorteio(atx ? 23 : 31)
    c.fillStyle = '#1d222a'
    c.fillRect(0, 0, w, h)
    c.lineWidth = 2
    for (let i = 0; i < 230; i++) {
      c.strokeStyle = r() > 0.5 ? '#2f3a46' : '#12151a'
      let [x, y] = [r() * w, r() * h]
      const lado = r() > 0.5 ? 1 : -1
      const fios = 1 + Math.floor(r() * 6)
      const [a, b, d] = [40 + r() * 190, 20 + r() * 80, 40 + r() * 190]
      for (let f = 0; f < fios; f++) {
        c.beginPath()
        c.moveTo(x + f * 6, y)
        c.lineTo(x + f * 6, y + a)
        c.lineTo(x + f * 6 + lado * b, y + a + b)
        c.lineTo(x + f * 6 + lado * b, y + a + b + d)
        c.stroke()
      }
    }
    for (let i = 0; i < 900; i++) {
      c.fillStyle = r() > 0.75 ? '#8d7440' : '#2a3038'
      c.fillRect(r() * w, r() * h, 3, 3)
    }
    c.fillStyle = 'rgba(225,230,236,.6)'
    c.font = '600 13px "Archivo Variable", sans-serif'
    for (let i = 0; i < 90; i++) {
      c.fillText(`${'RCLUQ'[Math.floor(r() * 5)]}${Math.floor(r() * 900)}`, r() * w, r() * h)
    }
  })
  return padrao({ map: desenho, roughness: 0.42, metalness: 0.1 })
}

// Texto impresso numa superfície, com fundo transparente
export function adesivo(linhas, { largura = 512, altura = 128, cor = '#dfe3e8', fundo, alinhar = 'center' } = {}) {
  const t = textura(largura, altura, (c) => {
    if (fundo) {
      c.fillStyle = fundo
      c.fillRect(0, 0, largura, altura)
    }
    c.fillStyle = cor
    c.textAlign = alinhar
    c.textBaseline = 'middle'
    linhas.forEach(({ texto, tamanho, y, peso = 700 }) => {
      c.font = `${peso} ${tamanho}px "Archivo Variable", sans-serif`
      c.fillText(texto, alinhar === 'center' ? largura / 2 : 24, y * altura, largura - 40)
    })
  })
  return padrao({ map: t, transparent: !fundo, roughness: 0.5, polygonOffset: true, polygonOffsetFactor: -2 })
}
