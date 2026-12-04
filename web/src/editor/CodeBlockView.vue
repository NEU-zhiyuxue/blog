<template>
  <node-view-wrapper class="yuque-code" :class="{ selected }">
    <span class="block-grip" data-drag-handle title="拖动" contenteditable="false">
      <svg viewBox="0 0 24 24" width="14" height="14"><circle cx="9" cy="6" r="1.2"/><circle cx="15" cy="6" r="1.2"/><circle cx="9" cy="12" r="1.2"/><circle cx="15" cy="12" r="1.2"/><circle cx="9" cy="18" r="1.2"/><circle cx="15" cy="18" r="1.2"/></svg>
    </span>
    <div class="yuque-code-bar" contenteditable="false">
      <input class="yuque-code-name" :value="node.attrs.title" placeholder="请输入代码块名称" @input="updateAttributes({ title: $event.target.value })" />
      <select class="yuque-code-select" :value="node.attrs.language || 'plaintext'" @change="updateAttributes({ language: $event.target.value })">
        <option v-for="lang in languages" :key="lang.id" :value="lang.id">{{ lang.label }}</option>
      </select>
      <button type="button" class="yuque-code-copy" title="复制" @click="copy">
        <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="1.6"><rect x="8" y="8" width="12" height="12" rx="1.5"/><path d="M4 16V5a1 1 0 0 1 1-1h11"/></svg>
      </button>
    </div>
    <div class="yuque-code-body">
      <div class="yuque-code-gutter" contenteditable="false">
        <span v-for="n in lineCount" :key="n">{{ n }}</span>
      </div>
      <node-view-content class="yuque-code-content" />
    </div>
  </node-view-wrapper>
</template>

<script setup>
import { computed } from 'vue'
import { NodeViewContent, NodeViewWrapper, nodeViewProps } from '@tiptap/vue-3'

const languages = [
  { id: 'plaintext', label: 'Plain Text' },
  { id: 'bash', label: 'Bash' },
  { id: 'c', label: 'C' },
  { id: 'cpp', label: 'C++' },
  { id: 'csharp', label: 'C#' },
  { id: 'java', label: 'Java' },
  { id: 'javascript', label: 'JavaScript' },
  { id: 'typescript', label: 'TypeScript' },
  { id: 'python', label: 'Python' },
  { id: 'go', label: 'Go' },
  { id: 'rust', label: 'Rust' },
  { id: 'sql', label: 'SQL' },
  { id: 'json', label: 'JSON' },
  { id: 'html', label: 'HTML' },
  { id: 'css', label: 'CSS' },
  { id: 'xml', label: 'XML' },
  { id: 'yaml', label: 'YAML' },
  { id: 'markdown', label: 'Markdown' },
  { id: 'php', label: 'PHP' }
]

const props = defineProps(nodeViewProps)

const lineCount = computed(() => {
  const text = props.node.textContent || ''
  return Math.max(1, text.split('\n').length)
})

async function copy() {
  await navigator.clipboard.writeText(props.node.textContent || '')
}
</script>
