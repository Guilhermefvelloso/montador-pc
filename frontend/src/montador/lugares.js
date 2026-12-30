// Onde cada peça fica na foto do PC montado, em % da largura e da altura.
// areas: o que acende. contorno: o que recebe o clique, quando é diferente das áreas.
// ancora: onde a linha da chamada encosta. zoom: [x, y, quantas vezes] na vitrine.
export const LUGARES = {
  GABINETE: {
    contorno: ['1,1 99,1 99,99 1,99'],
    areas: ['0,0 100,0 100,4.2 0,4.2', '0,0 1.6,0 1.6,100 0,100', '98.6,0 100,0 100,100 98.6,100', '0,97.6 100,97.6 100,100 0,100', '58,9.6 77,9.6 77.4,44.6 58,44.6', '67.6,67 77,67 77,82 98,82 98.6,97.6 67.4,97.6'],
    ancora: [98.4, 62.5], zoom: [50, 50, 1],
  },
  PLACA_MAE: {
    areas: ['8.4,13 14,9.6 24,9.6 25,13.2 53.8,13.2 53.8,44.6 8.4,44.6 8,40.5 13,40.5 9.6,27 9.6,18'],
    ancora: [13, 33], zoom: [31, 28, 1.75],
  },
  PROCESSADOR: {
    // o bloco em cima do processador e as duas mangueiras até o radiador
    areas: ['26,23.4 39.4,23.4 39.6,37 26,37', '39.6,27.3 42.4,27.3 42.5,33 43,36.2 43.8,37.1 45.3,36.1 47.2,33.3 50,28.9 52.8,24.4 55.6,20.6 58.3,17.2 61.1,14.7 63.9,12.8 66.7,11.4 70,10.3 73.9,9.3 77.8,8.9 80.6,8.9 82.2,7.4 83,9.8 77.8,11.4 73.9,13.1 70,15.6 65.6,18.9 61.1,23.3 57.8,27.2 54.4,31.1 51.1,35.6 48.3,39.4 45.6,42.8 43.3,44.4 41.7,44.8 40.3,43.9 39.7,41.1'],
    ancora: [30, 27], zoom: [36, 30, 2.3],
  },
  MEMORIA: { areas: ['43.9,17.4 46.2,17.4 46.2,41.6 43.9,41.6', '47.4,17.4 49.8,17.4 49.8,41.6 47.4,41.6'], ancora: [48.6, 20], zoom: [47, 29, 2.6] },
  ARMAZENAMENTO: { areas: ['19.6,39.8 40,39.8 40,44.2 14,44.2 14,41.6'], ancora: [19, 42.5], zoom: [28, 42, 2.5] },
  PLACA_DE_VIDEO: {
    areas: ['8.8,44.7 68.4,44.7 72.4,46.4 74.9,51 74.9,64 73.4,65.9 43.1,65.9 43.1,74.4 38.6,74.4 38.6,65.9 6,65.6 4.3,63.4 4.3,51.4'],
    ancora: [14, 62], zoom: [40, 56, 1.35],
  },
  FONTE: { areas: ['1.4,72.6 9,68.2 64.8,68.2 67.4,80.6 67.6,97.4 1.4,97.4'], ancora: [64, 87.5], zoom: [35, 79, 1.6] },
  VENTOINHA: {
    areas: ['77.2,9.4 86.6,9.4 87,8 92,8 98.4,10 98.6,82.4 77.6,82.4', '8,4.2 82.4,4.2 82.4,9.6 8,9.6', '1.6,17.4 9.6,17.4 9.8,40 7,44.2 1.6,44.2'],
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
