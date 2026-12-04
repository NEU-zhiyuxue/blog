<template>
  <div class="read-page" :class="{ 'demo-active': demo }">
    <div class="read-bar">
      <button class="btn ghost" type="button" :class="{ on: demo }" @click="toggleDemo">{{ demo ? '退出演示' : '演示' }}</button>
      <template v-if="demo">
        <button class="btn ghost" type="button" :class="{ on: tool === 'loupe' }" @click="tool = 'loupe'">放大镜</button>
        <button class="btn ghost" type="button" :class="{ on: tool === 'pen' }" @click="tool = 'pen'">彩笔</button>
        <label v-if="tool === 'pen'" class="demo-color" title="笔色">
          <input type="color" v-model="penColor" />
        </label>
        <button v-if="tool === 'pen'" class="btn ghost" type="button" @click="clearInk">清除批注</button>
      </template>
      <button class="btn" type="button" @click="toEdit">编辑</button>
    </div>
    <div class="demo-stage" ref="stageEl">
      <div class="doc-body doc-sheet" ref="bodyEl">
        <p v-if="error" class="error">{{ error }}</p>
        <template v-else-if="doc">
          <h1 class="doc-title">{{ doc.title }}</h1>
          <div class="doc-meta-line">
            <span>发布于 {{ formatTime(doc.publishedAt || doc.updatedAt) }}</span>
            <span class="doc-meta-sep">·</span>
            <span>更新于 {{ formatTime(doc.updatedAt) }}</span>
          </div>
          <div class="prose" ref="proseEl"></div>
        </template>
        <p v-else class="muted">加载中…</p>
      </div>
      <DemoLayer
        v-if="demo && bodyEl"
        ref="demoRef"
        :tool="tool"
        :color="penColor"
        :host-el="bodyEl"
      />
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
import DemoLayer from '../../components/DemoLayer.vue'

const route = useRoute()
const router = useRouter()
const adminDocTitle = inject('adminDocTitle', null)
const adminOutline = inject('adminOutline', null)
const doc = ref(null)
const error = ref('')
const proseEl = ref(null)
const bodyEl = ref(null)
const stageEl = ref(null)
const demoRef = ref(null)
const demo = ref(false)
const tool = ref('loupe')
const penColor = ref('#e11d48')

function scrollKey() {
  return `tech_blog_doc_scroll_${route.params.id}`
}

function saveScroll() {
  const main = document.querySelector('.kb-work-main')
  if (!main) return
  sessionStorage.setItem(scrollKey(), String(main.scrollTop))
}

function restoreScroll() {
  const main = document.querySelector('.kb-work-main')
  if (!main) return
  const raw = sessionStorage.getItem(scrollKey())
  if (raw == null) return
  const y = Number(raw)
  if (!Number.isFinite(y)) return
  requestAnimationFrame(() => {
    main.scrollTop = y
  })
}

function toEdit() {
  saveScroll()
  router.push(`/admin/knowledge-bases/${route.params.kbId}/documents/${route.params.id}/edit`)
}

function toggleDemo() {
  demo.value = !demo.value
  if (!demo.value) {
    tool.value = 'loupe'
  } else {
    nextTick(() => {
      demoRef.value?.syncClone?.()
      demoRef.value?.resizeInk?.()
    })
  }
}

function clearInk() {
  demoRef.value?.clearInk?.()
}

function applyHtml(html) {
  const d = document.createElement('div')
  d.innerHTML = html || ''
  ;[...d.querySelectorAll('h1,h2,h3')].forEach((el, i) => {
    if (!el.id) el.id = `h-${i}`
  })
  d.querySelectorAll('p').forEach(p => {
    if (!p.textContent && !p.querySelector('img,video,br,canvas,svg')) {
      p.innerHTML = '<br>'
    }
  })
  return d.innerHTML
}

async function load() {
  error.value = ''
  doc.value = null
  demo.value = false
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
    await nextTick()
    restoreScroll()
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
  saveScroll()
  if (adminDocTitle) adminDocTitle.value = ''
  if (adminOutline) adminOutline.value = []
})
</script>
