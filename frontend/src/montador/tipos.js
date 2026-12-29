// campo: nome do parâmetro na API e no link da montagem
export const TIPOS = [
  { id: 'PROCESSADOR', campo: 'processador', nome: 'Processador', artigo: 'o' },
  { id: 'PLACA_MAE', campo: 'placaMae', nome: 'Placa-mãe', artigo: 'a' },
  { id: 'MEMORIA', campo: 'memoria', nome: 'Memória', artigo: 'a' },
  { id: 'PLACA_DE_VIDEO', campo: 'placaDeVideo', nome: 'Placa de vídeo', artigo: 'a' },
  { id: 'ARMAZENAMENTO', campo: 'armazenamento', nome: 'SSD', artigo: 'o' },
  { id: 'FONTE', campo: 'fonte', nome: 'Fonte', artigo: 'a' },
  { id: 'GABINETE', campo: 'gabinete', nome: 'Gabinete', artigo: 'o' },
  { id: 'VENTOINHA', campo: 'ventoinha', nome: 'Ventoinhas', artigo: 'as' },
]

export const tipoPorId = id => TIPOS.find(t => t.id === id)

// No meio da frase: "SSD" continua maiúsculo
export const nomeNaFrase = tipo => (tipo.id === 'ARMAZENAMENTO' ? tipo.nome : tipo.nome.toLowerCase())

const formatador = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })
export const brl = valor => formatador.format(valor)

export const espec = (peca, nome) => peca?.especificacoes.find(e => e.nome === nome)?.valor
export const numero = (peca, nome) => parseInt(espec(peca, nome) ?? '0', 10)

const pecaDe = (montagem, tipo) => montagem?.pecas.find(p => p.tipo === tipo)

// Por que dá para seguir sem a peça; nulo quando ela é obrigatória ou já foi escolhida
export function motivoOpcional(montagem, tipo) {
  if (!montagem || pecaDe(montagem, tipo) || montagem.faltando.includes(tipo)) return null
  if (tipo === 'PLACA_DE_VIDEO') {
    return `Opcional: o ${pecaDe(montagem, 'PROCESSADOR').nome} já tem vídeo integrado. Para jogos pesados, escolha uma placa.`
  }
  const inclusas = numero(pecaDe(montagem, 'GABINETE'), 'Ventoinhas')
  return inclusas > 0 ? 'Opcional: o gabinete já vem com ventoinha. Dá para somar mais.' : null
}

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

// Sem ventoinha escolhida, vale dizer quantas já vêm no gabinete
export function textoVazio(montagem, tipo) {
  if (tipo === 'PLACA_DE_VIDEO' && motivoOpcional(montagem, tipo)) return 'Escolher (opcional)'
  const inclusas = tipo === 'VENTOINHA' ? numero(pecaDe(montagem, 'GABINETE'), 'Ventoinhas') : 0
  if (inclusas === 0) return 'Escolher'
  return inclusas === 1 ? '1 já vem no gabinete' : `${inclusas} já vêm no gabinete`
}

// "vazio", "ok", "aviso" ou "erro", para o LED da peça
export function estadoDaPeca(montagem, tipo) {
  if (!montagem?.pecas.some(p => p.tipo === tipo)) return 'vazio'
  const meus = montagem.problemas.filter(p => p.pecas.includes(tipo))
  if (meus.some(p => p.nivel === 'ERRO')) return 'erro'
  return meus.length > 0 ? 'aviso' : 'ok'
}

export const TEXTO_DO_ESTADO = {
  vazio: 'não escolhido',
  ok: 'combina',
  aviso: 'pede atenção',
  erro: 'não combina',
}
