import { api } from './api'
import { treeOrder } from './util'

const HOLD_MS = 400
const CANCEL_PX = 8
const MOUSE_PX = 4

function needsHold(e) {
  return e.pointerType === 'touch' || e.pointerType === 'pen'
}

export function useTreeDrag(docs, containerEl, reload) {
  let dragItem = null
  let dropInfo = null
  let dragging = false
  let suppressClick = false
  let moveFn = null
  let upFn = null
  let raf = 0
  let holdTimer = null
  let pointer = { x: 0, y: 0 }
  let lineEl = null
  let ghostEl = null

  function sameId(a, b) {
    return String(a ?? '') === String(b ?? '')
  }

  function isUnder(id, ancestorId) {
    if (id == null || ancestorId == null) return false
    const anc = String(ancestorId)
    let cur = docs.value.find(d => sameId(d.id, id))
    const seen = new Set()
    while (cur && cur.parentId != null && !seen.has(String(cur.id))) {
      if (sameId(cur.parentId, anc)) return true
      seen.add(String(cur.id))
      cur = docs.value.find(d => sameId(d.id, cur.parentId))
    }
    return false
  }

  function ordered() {
    return treeOrder(docs.value)
  }

  function clearHold() {
    if (holdTimer) {
      clearTimeout(holdTimer)
      holdTimer = null
    }
  }

  function detachPointer() {
    if (moveFn) window.removeEventListener('pointermove', moveFn)
    if (upFn) window.removeEventListener('pointerup', upFn)
    if (upFn) window.removeEventListener('pointercancel', upFn)
    moveFn = null
    upFn = null
  }

  function onNavClick(e) {
    if (!suppressClick) return
    suppressClick = false
    e.preventDefault()
    e.stopPropagation()
  }

  function onPointerDown(item, e) {
    if (e.button !== 0 || dragItem) return
    if (e.target.closest('.tree-twist, .nav-rename, .doc-ops')) return
    const startX = e.clientX
    const startY = e.clientY
    const hold = needsHold(e)
    dragItem = item
    clearHold()

    if (hold) {
      holdTimer = setTimeout(() => {
        holdTimer = null
        if (!dragItem || dragging) return
        startDrag(item)
        pointer = { x: startX, y: startY }
        if (!raf) raf = requestAnimationFrame(placeLine)
      }, HOLD_MS)
    }

    moveFn = (ev) => {
      const dist = Math.hypot(ev.clientX - startX, ev.clientY - startY)
      if (!dragging) {
        if (hold) {
          if (holdTimer && dist > CANCEL_PX) {
            clearHold()
            detachPointer()
            dragItem = null
          }
          return
        }
        if (dist < MOUSE_PX) return
        startDrag(item)
      }
      pointer = { x: ev.clientX, y: ev.clientY }
      if (!raf) raf = requestAnimationFrame(placeLine)
    }
    upFn = () => {
      clearHold()
      detachPointer()
      if (raf) cancelAnimationFrame(raf)
      raf = 0
      if (!dragging) {
        dragItem = null
        return
      }
      suppressClick = true
      const info = dropInfo
      const moved = dragItem
      endDrag()
      if (info && moved) commitMove(moved, info)
    }
    window.addEventListener('pointermove', moveFn)
    window.addEventListener('pointerup', upFn)
    window.addEventListener('pointercancel', upFn)
  }

  function startDrag(item) {
    dragging = true
    document.body.classList.add('tree-dragging-body')
    const row = containerEl.value?.querySelector(`[data-doc-id="${item.id}"]`)
    row?.classList.add('tree-src')
    lineEl = document.createElement('div')
    lineEl.className = 'tree-drop-line'
    ghostEl = document.createElement('div')
    ghostEl.className = 'tree-drag-ghost'
    ghostEl.textContent = item.title || ''
    document.body.append(lineEl, ghostEl)
  }

  function endDrag() {
    clearHold()
    dragging = false
    dragItem = null
    dropInfo = null
    document.body.classList.remove('tree-dragging-body')
    containerEl.value?.querySelectorAll('.tree-src').forEach(el => el.classList.remove('tree-src'))
    lineEl?.remove()
    ghostEl?.remove()
    lineEl = null
    ghostEl = null
  }

  function placeLine() {
    raf = 0
    if (!dragging || !containerEl.value || !lineEl) return
    const navRect = containerEl.value.getBoundingClientRect()
    const rows = []
    for (const el of containerEl.value.querySelectorAll('[data-doc-id]')) {
      const id = el.getAttribute('data-doc-id')
      if (sameId(id, dragItem.id) || isUnder(id, dragItem.id)) continue
      const item = ordered().find(d => sameId(d.id, id))
      if (!item) continue
      rows.push({ item, rect: el.getBoundingClientRect() })
    }
    let index = rows.length
    for (let i = 0; i < rows.length; i++) {
      const mid = rows[i].rect.top + rows[i].rect.height / 2
      if (pointer.y < mid) {
        index = i
        break
      }
    }
    const prev = index > 0 ? rows[index - 1].item : null
    const next = index < rows.length ? rows[index] : null
    let maxDepth = prev ? prev.depth + 1 : 0
    let minDepth = next ? next.item.depth : 0
    if (minDepth > maxDepth) minDepth = maxDepth
    let depth = Math.floor((pointer.x - navRect.left - 4) / 20)
    if (depth < minDepth) depth = minDepth
    if (depth > maxDepth) depth = maxDepth
    let parentId = null
    while (depth > 0) {
      parentId = null
      for (let i = index - 1; i >= 0; i--) {
        if (rows[i].item.depth === depth - 1) {
          parentId = rows[i].item.id
          break
        }
      }
      if (parentId != null && !sameId(parentId, dragItem.id) && !isUnder(parentId, dragItem.id)) break
      depth -= 1
      parentId = null
      if (depth < minDepth) break
    }
    if (depth === 0) parentId = null
    dropInfo = { parentId, beforeId: next ? next.item.id : null }
    const top = next ? next.rect.top : (index > 0 ? rows[index - 1].rect.bottom : navRect.top + 8)
    const left = navRect.left + 10 + depth * 14
    lineEl.style.top = `${top - 1}px`
    lineEl.style.left = `${left}px`
    lineEl.style.width = `${Math.max(24, navRect.right - left - 8)}px`
    ghostEl.style.left = `${pointer.x + 12}px`
    ghostEl.style.top = `${pointer.y + 14}px`
  }

  async function commitMove(item, info) {
    const id = item.id
    const parentId = info.parentId || null
    if (sameId(parentId, id) || isUnder(parentId, id)) return
    const sameParent = (d) => sameId(d.parentId || null, parentId)
    const list = docs.value
    const sibs = treeOrder(list).filter(d => sameParent(d) && !sameId(d.id, id))
    let index = sibs.length
    if (info.beforeId != null) {
      const at = sibs.findIndex(d => sameId(d.id, info.beforeId))
      if (at >= 0) index = at
    }
    if (sameId(item.parentId || null, parentId)) {
      const oldIndex = treeOrder(list).filter(sameParent).findIndex(d => sameId(d.id, id))
      if (oldIndex === index) return
    }
    const drag = list.find(d => sameId(d.id, id))
    if (!drag) return
    sibs.splice(index, 0, drag)
    await Promise.all(sibs.map((d, i) => {
      const moved = sameId(d.id, id)
      if (!moved && d.sortOrder === i) return null
      const body = { sortOrder: i }
      if (moved) body.parentId = parentId || 0
      return api(`/api/admin/documents/${d.id}`, { method: 'PUT', body: JSON.stringify(body) })
    }).filter(Boolean))
    await reload()
  }

  function cleanup() {
    clearHold()
    detachPointer()
    if (raf) cancelAnimationFrame(raf)
    raf = 0
    endDrag()
  }

  return { onPointerDown, onNavClick, cleanup }
}
