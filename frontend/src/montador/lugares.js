// Onde cada peça fica na foto do PC montado, em % da largura e da altura.
// areas: o que acende. contorno: o que recebe o clique, quando é diferente das áreas.
// ancora: onde a linha da chamada encosta. zoom: [x, y, quantas vezes] na vitrine.
export const LUGARES = {
  GABINETE: {
    contorno: ['1,1 99,1 99,99 1,99'],
    areas: ['0,0 100,0 100,4 0,4', '0,0 3,0 3,100 0,100', '97,0 100,0 100,100 97,100', '0,96 100,96 100,100 0,100', '55,11 77,11 77,45 55,45', '69,66 100,66 100,100 69,100'],
    ancora: [98.4, 62.5], zoom: [50, 50, 1],
  },
  PLACA_MAE: { areas: ['8,11 55,11 55,45 14,45 8,38'], ancora: [13, 33], zoom: [31, 28, 1.75] },
  PROCESSADOR: {
    areas: ['25,22 40,22 42,29 44,37 48,34 62,16 72,8 82,8 82,12 72,14 55,34 46,43 41,45 40,39 25,39'],
    ancora: [30, 27], zoom: [36, 30, 2.3],
  },
  MEMORIA: { areas: ['43,16 51,16 51,42 43,42'], ancora: [49, 20], zoom: [47, 29, 2.6] },
  ARMAZENAMENTO: { areas: ['14,39 40,39 40,45 14,45'], ancora: [19, 42.5], zoom: [28, 42, 2.5] },
  PLACA_DE_VIDEO: { areas: ['4,44 75,44 75,66 44,67 43,75 38,75 38,67 4,66'], ancora: [14, 62], zoom: [40, 56, 1.35] },
  FONTE: { areas: ['2,67 68,67 68,97 2,97'], ancora: [64, 87.5], zoom: [35, 79, 1.6] },
  VENTOINHA: {
    areas: ['77,9 98,9 98,83 77,83', '8,3 82,3 82,9 8,9', '2,17 10,17 10,42 2,42'],
    ancora: [90, 37.5], zoom: [80, 40, 2],
  },
}

// No montador, quatro chamadas de cada lado do PC, na altura do lugar de cada peça
export const LADOS = {
  esquerda: ['PROCESSADOR', 'PLACA_MAE', 'ARMAZENAMENTO', 'PLACA_DE_VIDEO'],
  direita: ['MEMORIA', 'VENTOINHA', 'GABINETE', 'FONTE'],
}

export function posicaoDaChamada(tipo) {
  const lado = LADOS.esquerda.includes(tipo) ? 'esquerda' : 'direita'
  return { lado, linha: LADOS[lado].indexOf(tipo) }
}
