<template>
  <node-view-wrapper class="file-block" :class="['mode-' + mode, { selected }]">
    <span class="block-grip" data-drag-handle title="拖动" contenteditable="false">
      <svg viewBox="0 0 24 24" width="14" height="14"><circle cx="9" cy="6" r="1.2"/><circle cx="15" cy="6" r="1.2"/><circle cx="9" cy="12" r="1.2"/><circle cx="15" cy="12" r="1.2"/><circle cx="9" cy="18" r="1.2"/><circle cx="15" cy="18" r="1.2"/></svg>
    </span>
    <div class="file-line" contenteditable="false">
      <span class="file-ico" :class="{ pdf: isPdf }">{{ isPdf ? 'PDF' : 'FILE' }}</span>
      <span class="file-name">{{ node.attrs.filename }}</span>
      <span v-if="sizeText" class="file-size">{{ sizeText }}</span>
      <a class="file-dl" :href="node.attrs.href" target="_blank" rel="noopener" title="下载" @mousedown.stop @click.stop>↓</a>
    </div>
    <div v-if="selected" class="mode-pop" contenteditable="false" @mousedown.prevent>
      <button type="button" :class="{ on: mode === 'title' }" @click="updateAttributes({ mode: 'title' })">标题</button>
      <button type="button" :class="{ on: mode === 'card' }" @click="updateAttributes({ mode: 'card' })">卡片</button>
    </div>
  </node-view-wrapper>
</template>

<script setup>
import { computed } from 'vue'
import { NodeViewWrapper, nodeViewProps } from '@tiptap/vue-3'
import { formatSize } from './formatSize'

const props = defineProps(nodeViewProps)
const mode = computed(() => props.node.attrs.mode === 'card' ? 'card' : 'title')
const isPdf = computed(() => String(props.node.attrs.filename || '').toLowerCase().endsWith('.pdf'))
const sizeText = computed(() => formatSize(props.node.attrs.size))
</script>
