<template>
  <node-view-wrapper class="doc-image" :class="['align-' + (node.attrs.align || 'center'), { selected }]">
    <div class="doc-image-frame">
    <span class="block-grip" data-drag-handle title="拖动" contenteditable="false">
      <svg viewBox="0 0 24 24" width="14" height="14"><circle cx="9" cy="6" r="1.2"/><circle cx="15" cy="6" r="1.2"/><circle cx="9" cy="12" r="1.2"/><circle cx="15" cy="12" r="1.2"/><circle cx="9" cy="18" r="1.2"/><circle cx="15" cy="18" r="1.2"/></svg>
    </span>
    <div v-if="selected && !cropping" class="img-bar" contenteditable="false" @mousedown.prevent>
      <button type="button" class="tool-btn" title="旋转" @click="rotate"><svg viewBox="0 0 24 24"><path d="M20 11a8 8 0 1 1-2.3-5.7"/><path d="M20 4v5h-5"/></svg></button>
      <button type="button" class="tool-btn" title="裁剪" @click="openCrop"><svg viewBox="0 0 24 24"><path d="M6 3v12a3 3 0 0 0 3 3h12"/><path d="M3 6h12a3 3 0 0 1 3 3v12"/></svg></button>
      <button type="button" class="tool-btn" title="缩小" @click="zoom(0.9)"><svg viewBox="0 0 24 24"><circle cx="11" cy="11" r="6"/><path d="m16 16 4 4M8 11h6"/></svg></button>
      <button type="button" class="tool-btn" title="放大" @click="zoom(1.1)"><svg viewBox="0 0 24 24"><circle cx="11" cy="11" r="6"/><path d="m16 16 4 4M11 8v6M8 11h6"/></svg></button>
      <span class="tool-sep"></span>
      <button type="button" class="tool-btn" title="左对齐" :class="{ 'is-active': node.attrs.align === 'left' }" @click="updateAttributes({ align: 'left' })"><svg viewBox="0 0 24 24"><path d="M4 6h16M4 12h10M4 18h14"/></svg></button>
      <button type="button" class="tool-btn" title="居中" :class="{ 'is-active': !node.attrs.align || node.attrs.align === 'center' }" @click="updateAttributes({ align: 'center' })"><svg viewBox="0 0 24 24"><path d="M4 6h16M7 12h10M5 18h14"/></svg></button>
      <button type="button" class="tool-btn" title="右对齐" :class="{ 'is-active': node.attrs.align === 'right' }" @click="updateAttributes({ align: 'right' })"><svg viewBox="0 0 24 24"><path d="M4 6h16M10 12h10M6 18h14"/></svg></button>
    </div>
    <img ref="imgEl" :src="node.attrs.src" :alt="node.attrs.alt || ''" :style="imgStyle" draggable="false" />
    <div v-if="cropping" class="crop-layer" contenteditable="false" @mousedown.prevent="drawCrop">
      <div v-if="box" class="crop-box" :style="boxStyle"></div>
    </div>
    <div v-if="cropping" class="img-bar crop-actions" contenteditable="false" @mousedown.prevent>
      <button type="button" class="tool-btn" title="确定" @click="applyCrop"><svg viewBox="0 0 24 24"><path d="m5 12 5 5L20 7"/></svg></button>
      <button type="button" class="tool-btn" title="取消" @click="cropping = false"><svg viewBox="0 0 24 24"><path d="m6 6 12 12M18 6 6 18"/></svg></button>
    </div>
    <span v-if="selected && !cropping" class="img-resize" title="等比例缩放" @mousedown.prevent="startResize"></span>
    </div>
  </node-view-wrapper>
</template>

<script setup>
import { computed, nextTick, ref } from 'vue'
import { NodeViewWrapper, nodeViewProps } from '@tiptap/vue-3'
import { getToken } from '../api'

const props = defineProps(nodeViewProps)
const imgEl = ref(null)
const cropping = ref(false)
const box = ref(null)

const imgStyle = computed(() => {
  const style = {}
  const width = props.node.attrs.width
  if (width) style.width = /^\d+$/.test(String(width)) ? `${width}px` : width
  const rot = Number(props.node.attrs.rotate || 0)
  if (rot) style.transform = `rotate(${rot}deg)`
  return style
})

const boxStyle = computed(() => {
  if (!box.value) return {}
  return { left: box.value.x + 'px', top: box.value.y + 'px', width: box.value.w + 'px', height: box.value.h + 'px' }
})

function rotate() {
  const n = (Number(props.node.attrs.rotate || 0) + 90) % 360
  props.updateAttributes({ rotate: n })
}

function zoom(factor) {
  const w = imgEl.value?.offsetWidth || 320
  props.updateAttributes({ width: String(Math.max(80, Math.round(w * factor))), height: null })
}

function startResize(e) {
  const startX = e.clientX
  const startW = imgEl.value?.offsetWidth || 320
  function move(ev) {
    props.updateAttributes({ width: String(Math.max(80, Math.round(startW + ev.clientX - startX))), height: null })
  }
  function up() {
    window.removeEventListener('mousemove', move)
    window.removeEventListener('mouseup', up)
  }
  window.addEventListener('mousemove', move)
  window.addEventListener('mouseup', up)
}

async function openCrop() {
  const img = imgEl.value
  const deg = Number(props.node.attrs.rotate || 0)
  if (img && deg) {
    const url = await uploadCanvas(drawRotated(img, deg))
    if (!url) return
    props.updateAttributes({ src: url, rotate: 0 })
    await nextTick()
    await new Promise(resolve => {
      const el = imgEl.value
      if (!el || el.complete) resolve()
      else el.onload = () => resolve()
    })
  }
  box.value = null
  cropping.value = true
}

function drawRotated(img, deg) {
  const nw = img.naturalWidth
  const nh = img.naturalHeight
  const canvas = document.createElement('canvas')
  const swap = deg % 180 !== 0
  canvas.width = swap ? nh : nw
  canvas.height = swap ? nw : nh
  const ctx = canvas.getContext('2d')
  ctx.translate(canvas.width / 2, canvas.height / 2)
  ctx.rotate(deg * Math.PI / 180)
  ctx.drawImage(img, -nw / 2, -nh / 2)
  return canvas
}

async function uploadCanvas(canvas) {
  const blob = await new Promise(resolve => canvas.toBlob(resolve, 'image/png'))
  if (!blob) return null
  const fd = new FormData()
  fd.append('file', new File([blob], 'crop.png', { type: 'image/png' }))
  const res = await fetch('/api/admin/upload', {
    method: 'POST',
    headers: { Authorization: `Bearer ${getToken()}` },
    body: fd
  })
  const data = await res.json()
  if (!res.ok) return null
  return data.item?.url || null
}

function drawCrop(e) {
  const rect = imgEl.value.getBoundingClientRect()
  const x0 = e.clientX - rect.left
  const y0 = e.clientY - rect.top
  function move(ev) {
    const x1 = Math.min(rect.width, Math.max(0, ev.clientX - rect.left))
    const y1 = Math.min(rect.height, Math.max(0, ev.clientY - rect.top))
    box.value = {
      x: Math.min(x0, x1),
      y: Math.min(y0, y1),
      w: Math.abs(x1 - x0),
      h: Math.abs(y1 - y0)
    }
  }
  function up() {
    window.removeEventListener('mousemove', move)
    window.removeEventListener('mouseup', up)
  }
  window.addEventListener('mousemove', move)
  window.addEventListener('mouseup', up)
}

async function applyCrop() {
  const img = imgEl.value
  const area = box.value
  if (!img || !area || area.w < 8 || area.h < 8) return
  const deg = Number(props.node.attrs.rotate || 0)
  const temp = deg ? drawRotated(img, deg) : document.createElement('canvas')
  if (!deg) {
    temp.width = img.naturalWidth
    temp.height = img.naturalHeight
    temp.getContext('2d').drawImage(img, 0, 0)
  }
  const sx = area.x / img.clientWidth * temp.width
  const sy = area.y / img.clientHeight * temp.height
  const sw = area.w / img.clientWidth * temp.width
  const sh = area.h / img.clientHeight * temp.height
  const canvas = document.createElement('canvas')
  canvas.width = Math.max(1, Math.round(sw))
  canvas.height = Math.max(1, Math.round(sh))
  canvas.getContext('2d').drawImage(temp, sx, sy, sw, sh, 0, 0, canvas.width, canvas.height)
  const url = await uploadCanvas(canvas)
  if (!url) return
  props.updateAttributes({ src: url, rotate: 0, width: String(Math.round(area.w)), height: null })
  cropping.value = false
}
</script>
