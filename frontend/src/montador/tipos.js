// campo: nome do parâmetro na API e no link da montagem
// slug: pedaço do endereço da vitrine, como em /montador/placa-de-video
// fatos: o que aparece no resumo de cada peça, com o rótulo curto quando o da API é longo
export const TIPOS = [
  {
    id: 'PROCESSADOR', campo: 'processador', slug: 'processador', nome: 'Processador', artigo: 'o', todos: 'os processadores',
    texto: 'Faz as contas do PC. O soquete dele precisa ser o mesmo da placa-mãe.',
    fatos: ['Soquete', 'Núcleos', 'Vídeo integrado', 'Consumo'],
  },
  {
    id: 'PLACA_MAE', campo: 'placaMae', slug: 'placa-mae', nome: 'Placa-mãe', artigo: 'a', todos: 'as placas-mãe',
    texto: 'Liga todas as peças. É ela que decide o soquete, o tipo de memória e o tamanho do gabinete.',
    fatos: ['Soquete', 'Memória', 'Tamanho', 'M.2'],
  },
  {
    id: 'MEMORIA', campo: 'memoria', slug: 'memoria', nome: 'Memória', artigo: 'a', todos: 'as memórias',
    texto: 'Guarda o que está aberto agora. DDR4 e DDR5 têm encaixes diferentes: siga o da placa-mãe.',
    fatos: ['Tipo', 'Kit', 'Velocidade'],
  },
  {
    id: 'PLACA_DE_VIDEO', campo: 'placaDeVideo', slug: 'placa-de-video', nome: 'Placa de vídeo', artigo: 'a', todos: 'as placas de vídeo',
    texto: 'Desenha a imagem na tela. Precisa caber no gabinete e ter uma fonte que dê conta dela.',
    fatos: ['Memória', 'Consumo', 'Comprimento'],
  },
  {
    id: 'ARMAZENAMENTO', campo: 'armazenamento', slug: 'ssd', nome: 'SSD', artigo: 'o', todos: 'os SSDs',
    texto: 'Guarda o sistema, os programas e os arquivos. NVMe vai direto na placa-mãe; SATA usa cabo.',
    fatos: ['Conexão', 'PCIe', 'Leitura'],
  },
  {
    id: 'FONTE', campo: 'fonte', slug: 'fonte', nome: 'Fonte', artigo: 'a', todos: 'as fontes',
    texto: 'Alimenta o PC inteiro. A potência recomendada já tem 40% de folga e respeita o mínimo da placa de vídeo.',
    fatos: ['Potência', 'Selo'],
  },
  {
    id: 'GABINETE', campo: 'gabinete', slug: 'gabinete', nome: 'Gabinete', artigo: 'o', todos: 'os gabinetes',
    texto: 'Abriga tudo. Precisa ter espaço para a placa-mãe e para a placa de vídeo.',
    fatos: ['Placa-mãe até', 'Vídeo até', 'Ventoinhas'],
  },
  {
    id: 'VENTOINHA', campo: 'ventoinha', slug: 'ventoinhas', nome: 'Ventoinhas', artigo: 'as', todos: 'as ventoinhas',
    texto: 'Fazem o ar circular pelas peças. Boa parte dos gabinetes já vem com algumas.',
    fatos: ['Quantidade', 'Tamanho', 'Iluminação'],
  },
]

export const tipoPorId = id => TIPOS.find(t => t.id === id)
export const tipoPorSlug = slug => TIPOS.find(t => t.slug === slug)

// No meio da frase: "SSD" continua maiúsculo
export const nomeNaFrase = tipo => (tipo.id === 'ARMAZENAMENTO' ? tipo.nome : tipo.nome.toLowerCase())
export const comArtigo = tipo => `${tipo.artigo} ${nomeNaFrase(tipo)}`

const formatador = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })
export const brl = valor => formatador.format(valor)

export const espec = (peca, nome) => peca?.especificacoes.find(e => e.nome === nome)?.valor
export const numero = (peca, nome) => parseInt(espec(peca, nome) ?? '0', 10)

export const pecaDe = (montagem, tipo) => montagem?.pecas.find(p => p.tipo === tipo)

// "2 x HyperX Fury" quando há mais de um kit de memória
export const kitsDe = (montagem, peca) => (peca?.tipo === 'MEMORIA' ? montagem.kitsDeMemoria : 1)
export const nomeComKits = (montagem, peca) => {
  const kits = kitsDe(montagem, peca)
  return kits > 1 ? `${kits} x ${peca.nome}` : peca.nome
}

// Por que dá para seguir sem a peça; nulo quando ela é obrigatória ou já foi escolhida
export function motivoOpcional(montagem, tipo) {
  if (!montagem || pecaDe(montagem, tipo) || montagem.faltando.includes(tipo)) return null
  if (tipo === 'PLACA_DE_VIDEO') {
    return `Opcional: o ${pecaDe(montagem, 'PROCESSADOR').nome} já tem vídeo integrado. Para jogos pesados, escolha uma placa.`
  }
  // "4 em 6 lugares"
  const [vem, lugares] = espec(pecaDe(montagem, 'GABINETE'), 'Ventoinhas')?.match(/\d+/g).map(Number) ?? []
  return vem > 0 ? `Opcional: o gabinete já vem com ${vem} ${vem > 1 ? 'ventoinhas' : 'ventoinha'} e tem lugar para ${lugares}.` : null
}

export const ventoinhasDoGabinete = montagem => numero(pecaDe(montagem, 'GABINETE'), 'Ventoinhas')

// Segue a ordem da lista. A placa de vídeo opcional também é um passo, a não ser que a pessoa pule.
export function proximoPasso(montagem, pulados) {
  const { faltando, completa } = montagem
  return TIPOS.find(({ id }) => {
    if (pecaDe(montagem, id)) return false
    if (faltando.includes(id)) return true
    if (pulados.includes(id)) return false
    if (id === 'PLACA_DE_VIDEO') return !completa
    return Boolean(pecaDe(montagem, 'GABINETE')) && !motivoOpcional(montagem, id)
  }) ?? null
}

// "vazio", "ok", "aviso" ou "erro"
export function estadoDaPeca(montagem, tipo) {
  if (!pecaDe(montagem, tipo)) return 'vazio'
  const meus = montagem.problemas.filter(p => p.pecas.includes(tipo))
  if (meus.some(p => p.nivel === 'ERRO')) return 'erro'
  return meus.length > 0 ? 'aviso' : 'ok'
}

export const TEXTO_DO_ESTADO = {
  vazio: 'Falta escolher',
  ok: 'Encaixa',
  aviso: 'Pede atenção',
  erro: 'Não encaixa',
}

// Na lista de tipos. Só falta escolher o que faz falta: sem gabinete, ainda não dá para saber das ventoinhas.
export function textoDoEstado(montagem, tipo) {
  const estado = estadoDaPeca(montagem, tipo)
  if (estado !== 'vazio') return TEXTO_DO_ESTADO[estado]
  if (tipo === 'VENTOINHA' && !pecaDe(montagem, 'GABINETE')) return 'Depende do gabinete'
  return motivoOpcional(montagem, tipo) ? 'Opcional' : TEXTO_DO_ESTADO.vazio
}

// O PC da foto liga quando não falta nada e nada impede de funcionar
export const estaLigado = montagem => Boolean(montagem?.completa) && montagem.situacao !== 'INCOMPATIVEL'
