<template>
  <div class="main-card">
    <div class="kb-hero">
      <div class="kb-hero-left">
        <div class="kb-hero-icon">
          <svg viewBox="0 0 24 24" width="32" height="32" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linejoin="round" stroke-linecap="round"><path d="M12 6.2c-1.7-1.1-3.8-1.6-6.5-1.4v13.2c2.7-.2 4.8.3 6.5 1.4 1.7-1.1 3.8-1.6 6.5-1.4V4.8c-2.7-.2-4.8.3-6.5 1.4z"/><path d="M12 6.2v13.2"/></svg>
        </div>
        <div>
          <h1>{{ kb.title || '知识库' }}</h1>
          <div class="kb-meta">
            <span>{{ tree.length }} 文档</span>
            <span v-if="kb.updatedAt">更新 {{ formatTime(kb.updatedAt) }}</span>
          </div>
        </div>
      </div>
    </div>

    <p v-if="kb.description" class="kb-intro">{{ kb.description }}</p>

    <p v-if="error" class="error">{{ error }}</p>
    <template v-for="doc in nested" :key="doc.docSlug || doc.id">
      <div
        v-if="doc.kind === 'group'"
        class="doc-row"
        :style="{ paddingLeft: (8 + doc.depth * 14) + 'px' }"
      >
        <button
          v-if="parents.has(String(doc.id))"
          type="button"
          class="tree-twist"
          :class="{ closed: collapsed && collapsed.has(String(doc.id)) }"
          @click.stop="toggle(doc.id)"
        >
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M6 9l6 6 6-6"/></svg>
        </button>
        <span v-else class="tree-twist-spacer"></span>
        <svg class="doc-row-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"><path d="M3 7.5A1.5 1.5 0 0 1 4.5 6H9l2 2h8.5A1.5 1.5 0 0 1 21 9.5v8A1.5 1.5 0 0 1 19.5 19h-15A1.5 1.5 0 0 1 3 17.5v-10z"/></svg>
        <div class="doc-row-title">{{ doc.title }}</div>
        <div class="doc-row-time">{{ formatTime(doc.updatedAt) }}</div>
      </div>
      <router-link
        v-else
        class="doc-row"
        :style="{ paddingLeft: (8 + doc.depth * 14) + 'px' }"
        :to="`${basePath}/${doc.docSlug}`"
      >
        <button
          v-if="parents.has(String(doc.id))"
          type="button"
          class="tree-twist"
          :class="{ closed: collapsed && collapsed.has(String(doc.id)) }"
          @click.stop.prevent="toggle(doc.id)"
        >
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M6 9l6 6 6-6"/></svg>
        </button>
        <span v-else class="tree-twist-spacer"></span>
        <svg class="doc-row-ico" viewBox="0 0 24 24" fill="currentColor"><path d="M7 3h7l5 5v13a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1zm7 1.5V9h4.5L14 4.5z"/></svg>
        <div class="doc-row-title">{{ doc.title }}</div>
        <div class="doc-row-time">{{ formatTime(doc.updatedAt) }}</div>
      </router-link>
    </template>
    <p v-if="!error && !nested.length" class="muted" style="padding:8px">暂无文档</p>
  </div>
</template>

<script setup>
import { computed, inject } from 'vue'
import { useRoute } from 'vue-router'
import { filterCollapsed, formatTime, parentIdSet, treeOrder } from '../util'

const route = useRoute()
const kb = inject('visitorKb')
const tree = inject('visitorTree')
const error = inject('visitorError')
const collapsed = inject('visitorCollapsed', null)
const injectedBase = inject('visitorBasePath', null)
const basePath = computed(() => injectedBase?.value || `/${route.params.kb}`)
const parents = computed(() => parentIdSet(tree.value))
const nested = computed(() => {
  const ordered = treeOrder(tree.value)
  return collapsed ? filterCollapsed(ordered, collapsed.value) : ordered
})

function toggle(id) {
  if (!collapsed) return
  const next = new Set(collapsed.value)
  const key = String(id)
  if (next.has(key)) next.delete(key)
  else next.add(key)
  collapsed.value = next
}
</script>
