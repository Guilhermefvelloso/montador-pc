import { useSyncExternalStore } from 'react'

// O que a pessoa escolheu em Configurações fica neste navegador. O index.html aplica a escolha antes de
// a página desenhar; aqui ela muda e avisa as telas. As regras dos dois precisam ser as mesmas.
const CHAVE = 'aparencia'
const raiz = document.documentElement
const sistemaCalmo = matchMedia('(prefers-reduced-motion: reduce)')
const sistemaEscuro = matchMedia('(prefers-color-scheme: dark)')
const ouvintes = new Set()

let escolha = ler()

function ler() {
  try {
    return JSON.parse(localStorage.getItem(CHAVE)) ?? {}
  } catch {
    return {} // sem armazenamento, vale o do sistema
  }
}

function aplicar() {
  raiz.dataset.tema = escolha.tema ?? (sistemaEscuro.matches ? 'escuro' : 'claro')
  raiz.style.colorScheme = raiz.dataset.tema === 'escuro' ? 'dark' : 'light'
  // a barra do navegador no celular acompanha a folha
  document.querySelector('meta[name=theme-color]').content = raiz.dataset.tema === 'escuro' ? '#1f2523' : '#ffffff'
  raiz.dataset.movimento = (escolha.movimento ?? (sistemaCalmo.matches ? 'reduzido' : 'ligado'))
  ouvintes.forEach(avisarTela => avisarTela())
}

sistemaCalmo.addEventListener('change', aplicar)
sistemaEscuro.addEventListener('change', aplicar)
// outra aba do site mudou a escolha
addEventListener('storage', e => { if (e.key === CHAVE) { escolha = ler(); aplicar() } })

export function escolher(mudanca) {
  escolha = { ...escolha, ...mudanca }
  try {
    localStorage.setItem(CHAVE, JSON.stringify(escolha))
  } catch {
    // vale só até fechar a página
  }
  aplicar()
}

function assinar(avisarTela) {
  ouvintes.add(avisarTela)
  return () => ouvintes.delete(avisarTela)
}

const temaEscolhido = () => escolha.tema ?? 'sistema'
export const useTemaEscolhido = () => useSyncExternalStore(assinar, temaEscolhido)
export const movimentoReduzido = () => raiz.dataset.movimento === 'reduzido'
export const useMovimentoReduzido = () => useSyncExternalStore(assinar, movimentoReduzido)
