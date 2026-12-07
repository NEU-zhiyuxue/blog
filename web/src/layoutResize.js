const SIDEBAR_KEY = 'tech_blog_sidebar_w'
const OUTLINE_KEY = 'tech_blog_outline_w'
const SIDEBAR_MIN = 180
const SIDEBAR_MAX = 520
const OUTLINE_MIN = 120
const OUTLINE_MAX = 420

function clamp(n, min, max) {
  return Math.min(max, Math.max(min, n))
}

export function applyLayoutWidths() {
  const root = document.documentElement
  const s = Number(localStorage.getItem(SIDEBAR_KEY))
  const o = Number(localStorage.getItem(OUTLINE_KEY))
  if (Number.isFinite(s)) root.style.setProperty('--sidebar', `${clamp(s, SIDEBAR_MIN, SIDEBAR_MAX)}px`)
  if (Number.isFinite(o)) root.style.setProperty('--outline', `${clamp(o, OUTLINE_MIN, OUTLINE_MAX)}px`)
}

function currentPx(varName, fallback) {
  const raw = getComputedStyle(document.documentElement).getPropertyValue(varName).trim()
  const n = Number.parseFloat(raw)
  return Number.isFinite(n) ? n : fallback
}

function startDrag(kind, ev) {
  ev.preventDefault()
  const startX = ev.clientX
  const startW = kind === 'sidebar'
    ? currentPx('--sidebar', 232)
    : currentPx('--outline', 168)
  const prevUserSelect = document.body.style.userSelect
  document.body.style.userSelect = 'none'
  document.documentElement.classList.add('is-resizing-layout')

  function onMove(e) {
    const dx = e.clientX - startX
    if (kind === 'sidebar') {
      const w = clamp(startW + dx, SIDEBAR_MIN, SIDEBAR_MAX)
      document.documentElement.style.setProperty('--sidebar', `${w}px`)
    } else {
      const w = clamp(startW - dx, OUTLINE_MIN, OUTLINE_MAX)
      document.documentElement.style.setProperty('--outline', `${w}px`)
    }
  }

  function onUp() {
    document.removeEventListener('pointermove', onMove)
    document.removeEventListener('pointerup', onUp)
    document.body.style.userSelect = prevUserSelect
    document.documentElement.classList.remove('is-resizing-layout')
    const s = currentPx('--sidebar', 232)
    const o = currentPx('--outline', 168)
    localStorage.setItem(SIDEBAR_KEY, String(Math.round(s)))
    localStorage.setItem(OUTLINE_KEY, String(Math.round(o)))
  }

  document.addEventListener('pointermove', onMove)
  document.addEventListener('pointerup', onUp)
}

function ensureHandle(el, kind) {
  if (!el || el.querySelector(`:scope > .layout-resize[data-kind="${kind}"]`)) return
  const handle = document.createElement('div')
  handle.className = 'layout-resize'
  handle.dataset.kind = kind
  handle.title = kind === 'sidebar' ? '拖动调整目录宽度' : '拖动调整大纲宽度'
  handle.addEventListener('pointerdown', (ev) => startDrag(kind, ev))
  el.appendChild(handle)
}

function scan(root = document) {
  root.querySelectorAll('.side:not(.side-slot), .kb-side-fill').forEach((el) => ensureHandle(el, 'sidebar'))
  root.querySelectorAll('.outline').forEach((el) => ensureHandle(el, 'outline'))
}

export function initLayoutResize() {
  applyLayoutWidths()
  scan()
  const mo = new MutationObserver(() => scan())
  mo.observe(document.body, { childList: true, subtree: true })
}
