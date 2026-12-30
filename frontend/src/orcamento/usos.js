// id: o nome que a API usa. slug: pedaço do endereço, como em ?uso=jogos-pesados
// pesam e regra: o que leva o dinheiro primeiro. É a ordem dos passos em Uso.java; se mudar lá, mude aqui.
export const USOS = [
  {
    id: 'JOGOS_LEVES', slug: 'jogos-leves', nome: 'Jogos leves', exemplo: 'Como CS2 e Valorant',
    pesam: ['PLACA_DE_VIDEO', 'PROCESSADOR'], regra: 'O dinheiro se divide entre a placa de vídeo e o processador.',
  },
  {
    id: 'JOGOS_PESADOS', slug: 'jogos-pesados', nome: 'Jogos pesados', exemplo: 'Lançamentos, com placa de vídeo forte',
    pesam: ['PLACA_DE_VIDEO'], regra: 'Até metade do dinheiro vai para a placa de vídeo.',
  },
  {
    id: 'ESTUDO_E_TRABALHO', slug: 'estudo-e-trabalho', nome: 'Estudo e trabalho', exemplo: 'Navegador, planilhas, aulas e programação',
    pesam: ['PROCESSADOR', 'MEMORIA', 'ARMAZENAMENTO'], regra: 'Sem placa de vídeo: o dinheiro vai para o SSD, o processador e a memória.',
  },
]

export const ORCAMENTO_MAXIMO = 100000

export const usoPorSlug = slug => USOS.find(u => u.slug === slug)
export const usoPorId = id => USOS.find(u => u.id === id)
export const enderecoDoOrcamento = (orcamento, uso) => `/por-orcamento?orcamento=${orcamento}&uso=${uso.slug}`

const inteiro = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 0 })
export const milhar = valor => (valor === '' ? '' : inteiro.format(valor))
