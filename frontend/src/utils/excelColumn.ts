/**
 * Convertit un index de colonne (1-based) en nom de colonne Excel.
 * 1 -> "A", 26 -> "Z", 27 -> "AA", 703 -> "AAA"
 */
export function intToExcelCol(column: number): string {
  let result = ''
  let n = Math.trunc(column)

  if (!Number.isFinite(n) || n < 1) return ''

  while (n > 0) {
    const rest = (n - 1) % 26
    result = String.fromCharCode(65 + rest) + result
    n = Math.floor((n - 1) / 26)
  }

  return result
}

/**
 * Convertit un nom de colonne Excel en index (1-based).
 * "A" -> 1, "Z" -> 26, "AA" -> 27
 */
export function excelColToInt(name: string): number {
  return name
    .toUpperCase()
    .split('')
    .reduce((acc, char) => acc * 26 + (char.charCodeAt(0) - 64), 0)
}
