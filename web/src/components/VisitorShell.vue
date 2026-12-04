<template>
  <div class="shell" :class="{ 'side-open': sideOpen }">
    <div class="side-backdrop" @click="sideOpen = false"></div>
    <aside class="side">
      <div class="brand">
        <img class="brand-logo" :src="logo" alt="" />
        <div class="brand-title">志于学</div>
      </div>

      <form class="side-search" @submit.prevent="goSearch">
        <input ref="searchEl" class="input side-search-input" v-model="q" placeholder="搜索" />
        <span class="kbd">Ctrl+J</span>
      </form>

      <nav class="nav" @click="sideOpen = false">
        <slot name="nav" />
      </nav>

      <div v-if="$slots.section" class="side-block">
        <div class="side-section-title">{{ sectionTitle }}</div>
        <nav class="nav" @click="sideOpen = false">
          <slot name="section" />
        </nav>
      </div>
    </aside>
    <div class="work">
      <header class="topbar">
        <div class="topbar-left">
          <button type="button" class="menu-btn" title="菜单" @click="sideOpen = !sideOpen">
            <svg viewBox="0 0 24 24"><path d="M4 7h16M4 12h16M4 17h16"/></svg>
          </button>
          <slot name="bar">{{ barTitle || brandTitle }}</slot>
        </div>
        <AccountEntry />
      </header>
      <main class="main" :class="{ 'main-flush': bare }">
        <slot />
      </main>
    </div>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AccountEntry from './AccountEntry.vue'
import logo from '../assets/zhiyuxue.jpg'

defineProps({
  brandTitle: { type: String, default: '志于学' },
  barTitle: { type: String, default: '' },
  sectionTitle: { type: String, default: '知识库' },
  bare: { type: Boolean, default: false }
})

const router = useRouter()
const route = useRoute()
const q = ref('')
const searchEl = ref(null)
const sideOpen = ref(false)

watch(() => route.fullPath, () => { sideOpen.value = false })

function goSearch() {
  const text = q.value.trim()
  sideOpen.value = false
  router.push(text ? { path: '/search', query: { q: text } } : '/search')
}

function onKey(e) {
  if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'j') {
    e.preventDefault()
    searchEl.value?.focus()
  }
}

onMounted(() => window.addEventListener('keydown', onKey))
onBeforeUnmount(() => window.removeEventListener('keydown', onKey))
</script>
