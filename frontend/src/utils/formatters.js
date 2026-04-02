export function onlyDigits(value) {
  return (value || '').replace(/\D/g, '')
}

export function maskPhoneBR(value) {
  const d = onlyDigits(value).slice(0, 11)
  if (!d) return ''
  if (d.length <= 2) return `(${d}`
  if (d.length <= 3) return `(${d.slice(0, 2)}) ${d.slice(2)}`
  if (d.length <= 7) return `(${d.slice(0, 2)}) ${d.slice(2, 3)} ${d.slice(3)}`
  return `(${d.slice(0, 2)}) ${d.slice(2, 3)} ${d.slice(3, 7)}-${d.slice(7, 11)}`
}

export function maskCpf(value) {
  const d = onlyDigits(value).slice(0, 11)
  if (!d) return ''
  if (d.length <= 3) return d
  if (d.length <= 6) return `${d.slice(0, 3)}-${d.slice(3)}`
  if (d.length <= 9) return `${d.slice(0, 3)}-${d.slice(3, 6)}-${d.slice(6)}`
  return `${d.slice(0, 3)}-${d.slice(3, 6)}-${d.slice(6, 9)}-${d.slice(9, 11)}`
}

export function maskCnpj(value) {
  const d = onlyDigits(value).slice(0, 14)
  if (!d) return ''
  if (d.length <= 2) return d
  if (d.length <= 5) return `${d.slice(0, 2)}-${d.slice(2)}`
  if (d.length <= 8) return `${d.slice(0, 2)}-${d.slice(2, 5)}-${d.slice(5)}`
  if (d.length <= 12) return `${d.slice(0, 2)}-${d.slice(2, 5)}-${d.slice(5, 8)}/${d.slice(8)}`
  return `${d.slice(0, 2)}-${d.slice(2, 5)}-${d.slice(5, 8)}/${d.slice(8, 12)}-${d.slice(12, 14)}`
}

export function maskCep(value) {
  const d = onlyDigits(value).slice(0, 8)
  if (!d) return ''
  if (d.length <= 5) return d
  return `${d.slice(0, 5)}-${d.slice(5, 8)}`
}

export function formatCurrencyBRLInput(value) {
  const digits = onlyDigits(value).slice(0, 12)
  if (!digits) return ''
  const amount = Number(digits) / 100
  return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(amount)
}

export function parseCurrencyBRL(value) {
  const digits = onlyDigits(value)
  if (!digits) return null
  return Number(digits) / 100
}

export function hasExactDigits(value, size) {
  return onlyDigits(value).length === size
}
