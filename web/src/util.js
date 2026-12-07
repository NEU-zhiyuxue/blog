export function formatTime(v) {
  if (!v) return ''
  const d = new Date(v)
  if (Number.isNaN(d.getTime())) return String(v)
  const pad = (n) => String(n).padStart(2, '0')
  return `${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

export function treeOrder(list) {
  const items = list || []
  const byParent = new Map()
  for (const d of items) {
    const key = d.parentId || 0
    if (!byParent.has(key)) byParent.set(key, [])
    byParent.get(key).push(d)
  }
  const out = []
  const seen = new Set()
  function walk(parentId, depth) {
    const kids = byParent.get(parentId || 0) || []
    for (const d of kids) {
      if (seen.has(d.id)) continue
      seen.add(d.id)
      out.push({ ...d, depth })
      walk(d.id, depth + 1)
    }
  }
  walk(0, 0)
  for (const d of items) {
    if (!seen.has(d.id)) out.push({ ...d, depth: 0 })
  }
  return out
}

export function parentIdSet(list) {
  const s = new Set()
  for (const d of list || []) {
    if (d.parentId != null && d.parentId !== 0) s.add(String(d.parentId))
  }
  return s
}

export function filterCollapsed(ordered, collapsed) {
  if (!collapsed || !collapsed.size) return ordered
  const hidden = new Set()
  const out = []
  for (const d of ordered) {
    const pid = d.parentId
    if (pid != null && pid !== 0 && (collapsed.has(String(pid)) || hidden.has(String(pid)))) {
      hidden.add(String(d.id))
      continue
    }
    out.push(d)
  }
  return out
}
export function buildOutline(html) {
  if (!html) return []
  const div = document.createElement('div')
  div.innerHTML = html
  const nodes = [...div.querySelectorAll('h1,h2,h3,h4,h5')]
  return nodes.map((el, i) => {
    const id = el.id || `h-${i}`
    el.id = id
    return {
      id,
      text: el.textContent || '',
      level: Number(el.tagName.substring(1))
    }
  })
}
