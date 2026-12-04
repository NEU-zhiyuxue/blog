<template>
  <VisitorShell bar-title="搜索" section-title="知识库">
    <template #nav>
      <router-link to="/">
        <svg class="nav-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M4 10.5 12 4l8 6.5V20a1 1 0 0 1-1 1h-5v-6H10v6H5a1 1 0 0 1-1-1v-9.5z"/></svg>
        <span class="nav-label">开始</span>
      </router-link>
    </template>
    <template #section>
      <router-link
        v-for="kb in home.knowledgeBases || []"
        :key="kb.kbSlug"
        :to="`/${kb.kbSlug}`"
      >
        <svg class="nav-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"><path d="M12 6.2c-1.7-1.1-3.8-1.6-6.5-1.4v13.2c2.7-.2 4.8.3 6.5 1.4 1.7-1.1 3.8-1.6 6.5-1.4V4.8c-2.7-.2-4.8.3-6.5 1.4z"/><path d="M12 6.2v13.2"/></svg>
        <span class="nav-label">{{ kb.title }}</span>
      </router-link>
    </template>

    <div class="main-card">
      <form class="search-bar" @submit.prevent="run">
        <input class="input" v-model="q" placeholder="搜索文章标题或正文" />
        <button class="btn" type="submit">搜索</button>
      </form>
      <p v-if="error" class="error">{{ error }}</p>
      <router-link
        v-for="item in items"
        :key="item.path"
        class="doc-row"
        :to="item.path"
      >
        <svg class="doc-row-ico" viewBox="0 0 24 24" fill="currentColor"><path d="M7 3h7l5 5v13a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1zm7 1.5V9h4.5L14 4.5z"/></svg>
        <div>
          <div class="doc-row-title">{{ item.title }}</div>
          <div class="doc-row-path">{{ item.excerpt || item.kbTitle }}</div>
        </div>
        <div class="doc-row-time">{{ item.kbTitle }}</div>
      </router-link>
      <p v-if="searched && !items.length" class="muted" style="padding:8px">无结果</p>
    </div>
  </VisitorShell>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import VisitorShell from '../components/VisitorShell.vue'
import { api } from '../api'

const route = useRoute()
const router = useRouter()
const home = reactive({ knowledgeBases: [] })
const q = ref(route.query.q || '')
const items = ref([])
const error = ref('')
const searched = ref(false)

async function run() {
  router.replace({ query: q.value ? { q: q.value } : {} })
  if (!q.value.trim()) {
    items.value = []
    searched.value = false
    return
  }
  error.value = ''
  try {
    const res = await api(`/api/public/search?q=${encodeURIComponent(q.value)}`)
    items.value = res.items || []
    searched.value = true
  } catch (e) {
    error.value = e.message
  }
}

onMounted(async () => {
  try {
    const res = await api('/api/public/home')
    home.knowledgeBases = res.knowledgeBases || []
  } catch (_) {}
  run()
})
</script>
