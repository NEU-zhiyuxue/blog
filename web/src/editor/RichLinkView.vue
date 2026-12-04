<template>
  <node-view-wrapper class="rich-link" :class="'mode-' + (node.attrs.mode || 'title')">
    <span class="block-grip" data-drag-handle title="拖动" contenteditable="false">
      <svg viewBox="0 0 24 24" width="14" height="14"><circle cx="9" cy="6" r="1.2"/><circle cx="15" cy="6" r="1.2"/><circle cx="9" cy="12" r="1.2"/><circle cx="15" cy="12" r="1.2"/><circle cx="9" cy="18" r="1.2"/><circle cx="15" cy="18" r="1.2"/></svg>
    </span>
    <div v-if="node.attrs.mode === 'card'" class="link-card" contenteditable="false">
      <span class="link-card-ico" aria-hidden="true">
        <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.6"><path d="M7 3h7l5 5v13a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1z"/><path d="M14 3v6h6M8 13h8M8 17h5" stroke="var(--accent)"/></svg>
      </span>
      <span class="link-card-text">
        <span class="link-card-title">{{ title }}</span>
        <span class="link-card-sub">{{ node.attrs.href }}</span>
      </span>
    </div>
    <a v-else-if="node.attrs.mode !== 'embed'" class="rich-link-a" :href="node.attrs.href" target="_blank" rel="noopener" contenteditable="false" @click.prevent>{{ node.attrs.label || node.attrs.href }}</a>
    <iframe v-else class="link-frame" :src="node.attrs.href" :title="node.attrs.label || node.attrs.href"></iframe>
  </node-view-wrapper>
</template>

<script setup>
import { computed } from 'vue'
import { NodeViewWrapper, nodeViewProps } from '@tiptap/vue-3'

const props = defineProps(nodeViewProps)
const title = computed(() => {
  const label = props.node.attrs.label || ''
  const href = props.node.attrs.href || ''
  if (label && label !== href) return label
  try { return new URL(href).hostname } catch { return label || href || '链接' }
})
</script>
