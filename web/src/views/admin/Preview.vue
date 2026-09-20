<template>
  <div class="read-page">
    <div class="read-bar">
      <button class="btn" type="button" @click="toEdit">编辑</button>
    </div>
    <div class="doc-body">
      <p v-if="error" class="error">{{ error }}</p>
      <template v-else-if="doc">
        <h1 class="doc-title">{{ doc.title }}</h1>
        <div class="doc-meta-line">更新于 {{ formatTime(doc.updatedAt) }}</div>
        <div class="prose" ref="proseEl"></div>
      </template>
      <p v-else class="muted">加载中…</p>
    </div>
  </div>
</template>

<script setup>
import { inject, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../../api'
import { buildOutline, formatTime } from '../../util'
import { paintCodeBlocks } from '../../editor/highlight'
import { paintMath } from '../../editor/math'

const route = useRoute()
const router = useRouter()
const adminDocTitle = inject('adminDocTitle', null)
const adminOutline = inject('adminOutline', null)
const doc = ref(null)
const error = ref('')
const proseEl = ref(null)

function toEdit() {
  router.push(`/admin/knowledge-bases/${route.params.kbId}/documents/${route.params.id}/edit`)
}

function applyHtml(html) {
  const d = document.createElement('div')
  d.innerHTML = html || ''
  ;[...d.querySelectorAll('h1,h2,h3')].forEach((el, i) => {
    if (!el.id) el.id = `h-${i}`
  })
  return d.innerHTML
}

async function load() {
  error.value = ''
  doc.value = null
  try {
    const res = await api(`/api/admin/documents/${route.params.id}`)
    doc.value = res
    if (adminDocTitle) adminDocTitle.value = res.title || ''
    await nextTick()
    if (proseEl.value) {
      proseEl.value.innerHTML = applyHtml(res.contentHtml)
      paintCodeBlocks(proseEl.value)
      paintMath(proseEl.value)
      if (adminOutline) adminOutline.value = buildOutline(proseEl.value.innerHTML)
    }
  } catch (e) {
    error.value = e.message
  }
}

onMounted(load)
watch(() => route.params.id, load)
watch(() => adminDocTitle && adminDocTitle.value, (v) => {
  if (doc.value && v && v !== '编辑') doc.value.title = v
})
onBeforeUnmount(() => {
  if (adminDocTitle) adminDocTitle.value = ''
  if (adminOutline) adminOutline.value = []
})
</script>
