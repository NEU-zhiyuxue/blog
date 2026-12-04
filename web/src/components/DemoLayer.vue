<template>
  <div
    ref="layerEl"
    class="demo-layer"
    :class="{ 'is-pen': tool === 'pen', 'is-loupe': tool === 'loupe' }"
    @pointerdown="onLayerDown"
    @pointermove="onLayerMove"
  >
    <canvas ref="inkEl" class="demo-ink"></canvas>
    <div v-if="sel" class="demo-sel" :style="selStyle"></div>
    <div
      v-if="zoom"
      class="demo-zoom"
      :style="zoomBox"
      @pointerdown.stop
    >
      <div class="demo-zoom-hd" @pointerdown="onZoomDragStart">
        <span>放大预览</span>
        <button type="button" class="demo-zoom-close" title="关闭" @click.stop="closeZoom">×</button>
      </div>
      <div class="demo-zoom-body" :style="zoomBodyStyle">
        <div class="demo-zoom-view" :style="zoomView" v-html="cloneHtml"></div>
        <canvas
          ref="zoomInkEl"
          class="demo-zoom-ink"
          :class="{ active: tool === 'pen' }"
          @pointerdown="onZoomPenDown"
          @pointermove="onZoomPenMove"
        ></canvas>
      </div>
      <div class="demo-zoom-handle" title="等比缩放" @pointerdown.stop="onZoomResizeStart"></div>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'

const props = defineProps({
  tool: { type: String, default: 'loupe' },
  color: { type: String, default: '#e11d48' },
  hostEl: { type: Object, default: null }
})

const layerEl = ref(null)
const inkEl = ref(null)
const zoomInkEl = ref(null)
const cloneHtml = ref('')
const sel = ref(null)
const zoom = ref(null)
const zoomBox = ref({})
const zoomView = ref({})
const zoomBodyStyle = ref({})
const selStyle = ref({})

let drawing = false
let zoomDrawing = false
let selecting = false
let draggingZoom = false
let resizingZoom = false
let last = null
let zoomLast = null
let start = null
let dragOrigin = null
let resizeOrigin = null

function localPos(e, el) {
  const r = el?.getBoundingClientRect()
  if (!r) return { x: 0, y: 0 }
  return { x: e.clientX - r.left, y: e.clientY - r.top }
}

function sizeCanvas(canvas, w, h) {
  if (!canvas) return
  const dpr = window.devicePixelRatio || 1
  canvas.width = Math.max(1, Math.floor(w * dpr))
  canvas.height = Math.max(1, Math.floor(h * dpr))
  canvas.style.width = w + 'px'
  canvas.style.height = h + 'px'
  const ctx = canvas.getContext('2d')
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
  ctx.lineCap = 'round'
  ctx.lineJoin = 'round'
}

function resizeInk() {
  const canvas = inkEl.value
  const layer = layerEl.value
  if (!canvas || !layer) return
  const r = layer.getBoundingClientRect()
  sizeCanvas(canvas, r.width, r.height)
}

function syncClone() {
  const host = props.hostEl
  if (!host) return
  const wrap = document.createElement('div')
  wrap.className = host.className || 'doc-body'
  wrap.innerHTML = host.innerHTML
  cloneHtml.value = wrap.outerHTML
}

function hostOffset() {
  const host = props.hostEl
  const layer = layerEl.value
  if (!host || !layer) return { ox: 0, oy: 0, hw: 0, hh: 0 }
  const lr = layer.getBoundingClientRect()
  const hr = host.getBoundingClientRect()
  return {
    ox: hr.left - lr.left,
    oy: hr.top - lr.top,
    hw: hr.width,
    hh: hr.height
  }
}

function applyZoomLayout() {
  const z = zoom.value
  const layer = layerEl.value
  if (!z || !layer) return
  const { ox, oy, hw } = hostOffset()
  const lr = layer.getBoundingClientRect()
  const scale = z.scale
  const bodyW = z.sw * scale
  const bodyH = z.sh * scale
  const left = Math.min(Math.max(8, z.left), Math.max(8, lr.width - bodyW - 8))
  const top = Math.min(Math.max(8, z.top), Math.max(8, lr.height - bodyH - 44))
  z.left = left
  z.top = top
  zoomBox.value = {
    left: left + 'px',
    top: top + 'px',
    width: bodyW + 'px'
  }
  zoomBodyStyle.value = {
    width: bodyW + 'px',
    height: bodyH + 'px'
  }
  zoomView.value = {
    width: hw + 'px',
    transform: `translate(${-z.sx * scale}px, ${-z.sy * scale}px) scale(${scale})`,
    transformOrigin: '0 0'
  }
  nextTick(() => {
    const c = zoomInkEl.value
    if (!c) return
    if (c.style.width === bodyW + 'px' && c.style.height === bodyH + 'px') return
    sizeCanvas(c, bodyW, bodyH)
  })
}

function onLayerDown(e) {
  if (e.button !== 0) return
  if (props.tool === 'pen') {
    e.preventDefault()
    drawing = true
    last = localPos(e, inkEl.value)
    strokeOn(inkEl.value, last, last)
    bindUp(() => { drawing = false; last = null })
    return
  }
  if (props.tool === 'loupe') {
    e.preventDefault()
    closeZoom()
    selecting = true
    start = localPos(e, layerEl.value)
    sel.value = { x: start.x, y: start.y, w: 0, h: 0 }
    updateSelStyle()
    bindUp(() => {
      selecting = false
      finishSelect()
    })
  }
}

function onLayerMove(e) {
  if (props.tool === 'pen' && drawing) {
    const p = localPos(e, inkEl.value)
    strokeOn(inkEl.value, last, p)
    last = p
    return
  }
  if (props.tool === 'loupe' && selecting && start) {
    const p = localPos(e, layerEl.value)
    sel.value = {
      x: Math.min(start.x, p.x),
      y: Math.min(start.y, p.y),
      w: Math.abs(p.x - start.x),
      h: Math.abs(p.y - start.y)
    }
    updateSelStyle()
  }
  if (draggingZoom && dragOrigin && zoom.value) {
    const layer = layerEl.value
    const lr = layer.getBoundingClientRect()
    zoom.value.left = dragOrigin.left + (e.clientX - dragOrigin.mx)
    zoom.value.top = dragOrigin.top + (e.clientY - dragOrigin.my)
    const bodyW = zoom.value.sw * zoom.value.scale
    const bodyH = zoom.value.sh * zoom.value.scale
    zoom.value.left = Math.min(Math.max(8, zoom.value.left), Math.max(8, lr.width - bodyW - 8))
    zoom.value.top = Math.min(Math.max(8, zoom.value.top), Math.max(8, lr.height - bodyH - 44))
    applyZoomLayout()
  }
  if (resizingZoom && resizeOrigin && zoom.value) {
    const dx = e.clientX - resizeOrigin.mx
    const dy = e.clientY - resizeOrigin.my
    const delta = Math.max(dx, dy)
    const next = Math.min(4, Math.max(1.2, resizeOrigin.scale * (1 + delta / Math.max(resizeOrigin.bw, 1))))
    zoom.value.scale = next
    applyZoomLayout()
  }
}

function updateSelStyle() {
  const s = sel.value
  if (!s) return
  selStyle.value = {
    left: s.x + 'px',
    top: s.y + 'px',
    width: s.w + 'px',
    height: s.h + 'px'
  }
}

function finishSelect() {
  const s = sel.value
  start = null
  if (!s || s.w < 24 || s.h < 24) {
    sel.value = null
    return
  }
  const host = props.hostEl
  const layer = layerEl.value
  if (!host || !layer) {
    sel.value = null
    return
  }
  syncClone()
  const { ox, oy } = hostOffset()
  const lr = layer.getBoundingClientRect()
  const sx = s.x - ox
  const sy = s.y - oy
  const sw = s.w
  const sh = s.h
  const maxW = lr.width * 0.9
  const maxH = (lr.height - 48) * 0.85
  const scale = Math.min(2.4, maxW / sw, maxH / sh)
  const bodyW = sw * scale
  const bodyH = sh * scale
  zoom.value = {
    sx, sy, sw, sh, scale,
    left: Math.min(Math.max(8, s.x + s.w / 2 - bodyW / 2), Math.max(8, lr.width - bodyW - 8)),
    top: Math.min(Math.max(8, s.y), Math.max(8, lr.height - bodyH - 44))
  }
  sel.value = null
  applyZoomLayout()
}

function onZoomDragStart(e) {
  if (e.button !== 0 || e.target.closest('.demo-zoom-close')) return
  e.preventDefault()
  draggingZoom = true
  dragOrigin = {
    mx: e.clientX,
    my: e.clientY,
    left: zoom.value.left,
    top: zoom.value.top
  }
  bindUp(() => { draggingZoom = false; dragOrigin = null })
}

function onZoomResizeStart(e) {
  if (e.button !== 0 || !zoom.value) return
  e.preventDefault()
  resizingZoom = true
  resizeOrigin = {
    mx: e.clientX,
    my: e.clientY,
    scale: zoom.value.scale,
    bw: zoom.value.sw * zoom.value.scale
  }
  bindUp(() => { resizingZoom = false; resizeOrigin = null })
}

function onZoomPenDown(e) {
  if (props.tool !== 'pen' || e.button !== 0) return
  e.preventDefault()
  e.stopPropagation()
  zoomDrawing = true
  zoomLast = localPos(e, zoomInkEl.value)
  strokeOn(zoomInkEl.value, zoomLast, zoomLast)
  bindUp(() => { zoomDrawing = false; zoomLast = null })
}

function onZoomPenMove(e) {
  if (!zoomDrawing || props.tool !== 'pen') return
  const p = localPos(e, zoomInkEl.value)
  strokeOn(zoomInkEl.value, zoomLast, p)
  zoomLast = p
}

function strokeOn(canvas, from, to) {
  if (!canvas || !from || !to) return
  const ctx = canvas.getContext('2d')
  ctx.strokeStyle = props.color
  ctx.lineWidth = 3
  ctx.beginPath()
  ctx.moveTo(from.x, from.y)
  ctx.lineTo(to.x, to.y)
  ctx.stroke()
}

function closeZoom() {
  zoom.value = null
  sel.value = null
}

function bindUp(fn) {
  const up = () => {
    fn()
    window.removeEventListener('pointerup', up)
    window.removeEventListener('pointercancel', up)
  }
  window.addEventListener('pointerup', up)
  window.addEventListener('pointercancel', up)
}

function clearInk() {
  for (const canvas of [inkEl.value, zoomInkEl.value]) {
    if (!canvas) continue
    const ctx = canvas.getContext('2d')
    ctx.setTransform(1, 0, 0, 1, 0, 0)
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    const dpr = window.devicePixelRatio || 1
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
    ctx.lineCap = 'round'
    ctx.lineJoin = 'round'
  }
}

watch(() => props.hostEl, async () => {
  await nextTick()
  resizeInk()
  syncClone()
})

watch(() => props.tool, () => {
  selecting = false
  drawing = false
  if (props.tool === 'loupe') syncClone()
})

watch(zoom, async (v) => {
  if (!v) return
  await nextTick()
  applyZoomLayout()
})

let ro = null
onMounted(async () => {
  await nextTick()
  resizeInk()
  syncClone()
  window.addEventListener('resize', resizeInk)
  if (typeof ResizeObserver !== 'undefined' && layerEl.value) {
    ro = new ResizeObserver(() => resizeInk())
    ro.observe(layerEl.value)
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeInk)
  ro?.disconnect()
})

defineExpose({ clearInk, syncClone, resizeInk, closeZoom })
</script>
