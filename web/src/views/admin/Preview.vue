<template>
  <div class="read-page" :class="{ 'demo-active': demo }">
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
const docChrome = inject('docChrome', null)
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
  if (raw == null) {
    main.scrollTop = 0
    return
  }
  const y = Number(raw)
  if (!Number.isFinite(y)) {
    main.scrollTop = 0
    return
  }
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
  if (docChrome) docChrome.demo = demo.value
  if (!demo.value) {
    tool.value = 'loupe'
    if (docChrome) docChrome.tool = 'loupe'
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

function bindChrome() {
  if (!docChrome) return
  docChrome.demo = demo.value
  docChrome.tool = tool.value
  docChrome.penColor = penColor.value
  docChrome.toggleDemo = toggleDemo
  docChrome.clearInk = clearInk
  docChrome.toEdit = toEdit
}

function applyHtml(html) {
  const d = document.createElement('div')
  d.innerHTML = html || ''
  ;[...d.querySelectorAll('h1,h2,h3,h4,h5')].forEach((el, i) => {
    if (!el.id) el.id = `h-${i}`
  })
  d.querySelectorAll('p').forEach(p => {
    if (!p.textContent && !p.querySelector('img,video,br,canvas,svg,[data-type],[data-latex]')) {
      p.innerHTML = '<br>'
    }
  })
  return d.innerHTML
}

async function load() {
  error.value = ''
  doc.value = null
  demo.value = false
  if (docChrome) {
    docChrome.demo = false
    docChrome.tool = 'loupe'
  }
  const main = document.querySelector('.kb-work-main')
  if (main) main.scrollTop = 0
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

onMounted(() => {
  bindChrome()
  load()
})
watch(() => route.params.id, load)
watch(tool, (v) => { if (docChrome) docChrome.tool = v })
watch(penColor, (v) => { if (docChrome) docChrome.penColor = v })
watch(() => docChrome && docChrome.tool, (v) => {
  if (v && v !== tool.value) tool.value = v
})
watch(() => docChrome && docChrome.penColor, (v) => {
  if (v && v !== penColor.value) penColor.value = v
})
watch(() => adminDocTitle && adminDocTitle.value, (v) => {
  if (doc.value && v && v !== '编辑') doc.value.title = v
})
onBeforeUnmount(() => {
  saveScroll()
  if (adminDocTitle) adminDocTitle.value = ''
  if (adminOutline) adminOutline.value = []
  if (docChrome) {
    docChrome.demo = false
    docChrome.toggleDemo = () => {}
    docChrome.clearInk = () => {}
    docChrome.toEdit = () => {}
  }
})
</script>
