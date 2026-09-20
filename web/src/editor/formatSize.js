export function formatSize(n) {
  const v = Number(n) || 0
  if (!v) return ''
  if (v < 1024) return v + ' B'
  if (v < 1048576) return (v / 1024).toFixed(1) + ' KB'
  return (v / 1048576).toFixed(1) + ' MB'
}
