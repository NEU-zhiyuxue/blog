<template>
  <node-view-wrapper class="doc-video" :class="['align-' + (node.attrs.align || 'center'), { selected }]">
    <div class="doc-video-frame">
      <span class="block-grip" data-drag-handle title="拖动" contenteditable="false">
        <svg viewBox="0 0 24 24" width="14" height="14"><circle cx="9" cy="6" r="1.2"/><circle cx="15" cy="6" r="1.2"/><circle cx="9" cy="12" r="1.2"/><circle cx="15" cy="12" r="1.2"/><circle cx="9" cy="18" r="1.2"/><circle cx="15" cy="18" r="1.2"/></svg>
      </span>
      <div v-if="selected" class="img-bar" contenteditable="false" @mousedown.prevent>
        <button type="button" class="tool-btn" title="缩小" @click="zoom(0.9)"><svg viewBox="0 0 24 24"><circle cx="11" cy="11" r="6"/><path d="m16 16 4 4M8 11h6"/></svg></button>
        <button type="button" class="tool-btn" title="放大" @click="zoom(1.1)"><svg viewBox="0 0 24 24"><circle cx="11" cy="11" r="6"/><path d="m16 16 4 4M11 8v6M8 11h6"/></svg></button>
        <span class="tool-sep"></span>
        <button type="button" class="tool-btn" title="左对齐" :class="{ 'is-active': node.attrs.align === 'left' }" @click="updateAttributes({ align: 'left' })"><svg viewBox="0 0 24 24"><path d="M4 6h16M4 12h10M4 18h14"/></svg></button>
        <button type="button" class="tool-btn" title="居中" :class="{ 'is-active': !node.attrs.align || node.attrs.align === 'center' }" @click="updateAttributes({ align: 'center' })"><svg viewBox="0 0 24 24"><path d="M4 6h16M7 12h10M5 18h14"/></svg></button>
        <button type="button" class="tool-btn" title="右对齐" :class="{ 'is-active': node.attrs.align === 'right' }" @click="updateAttributes({ align: 'right' })"><svg viewBox="0 0 24 24"><path d="M4 6h16M10 12h10M6 18h14"/></svg></button>
      </div>
      <video ref="videoEl" :src="node.attrs.src" :style="videoStyle" controls draggable="false"></video>
      <span v-if="selected" class="img-resize" title="等比例缩放" @mousedown.prevent="startResize"></span>
    </div>
  </node-view-wrapper>
</template>

<script setup>
import { computed, ref } from 'vue'
import { NodeViewWrapper, nodeViewProps } from '@tiptap/vue-3'

const props = defineProps(nodeViewProps)
const videoEl = ref(null)

const videoStyle = computed(() => {
  const width = props.node.attrs.width
  if (!width) return {}
  return { width: /^\d+$/.test(String(width)) ? `${width}px` : width }
})

function zoom(factor) {
  const w = videoEl.value?.offsetWidth || 480
  props.updateAttributes({ width: String(Math.max(160, Math.round(w * factor))) })
}

function startResize(e) {
  const startX = e.clientX
  const startW = videoEl.value?.offsetWidth || 480
  function move(ev) {
    props.updateAttributes({ width: String(Math.max(160, Math.round(startW + ev.clientX - startX))) })
  }
  function up() {
    window.removeEventListener('mousemove', move)
    window.removeEventListener('mouseup', up)
  }
  window.addEventListener('mousemove', move)
  window.addEventListener('mouseup', up)
}
</script>
