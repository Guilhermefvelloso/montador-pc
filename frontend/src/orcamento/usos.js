// id: o nome que a API usa. slug: pedaço do endereço, como em ?uso=jogos-pesados
export const USOS = [
  { id: 'JOGOS_LEVES', slug: 'jogos-leves', nome: 'Jogos leves', exemplo: 'Como CS2 e Valorant' },
  { id: 'JOGOS_PESADOS', slug: 'jogos-pesados', nome: 'Jogos pesados', exemplo: 'Lançamentos, com placa de vídeo forte' },
  { id: 'ESTUDO_E_TRABALHO', slug: 'estudo-e-trabalho', nome: 'Estudo e trabalho', exemplo: 'Navegador, planilhas, aulas e programação' },
]

export const ORCAMENTO_MAXIMO = 100000

export const usoPorSlug = slug => USOS.find(u => u.slug === slug)
export const usoPorId = id => USOS.find(u => u.id === id)
export const enderecoDoOrcamento = (orcamento, uso) => `/por-orcamento?orcamento=${orcamento}&uso=${uso.slug}`

const inteiro = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 0 })
export const milhar = valor => (valor === '' ? '' : inteiro.format(valor))
