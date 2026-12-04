<template>
  <VisitorShell bar-title="开始" section-title="知识库">
    <template #nav>
      <router-link to="/">
        <svg class="nav-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M4 10.5 12 4l8 6.5V20a1 1 0 0 1-1 1h-5v-6H10v6H5a1 1 0 0 1-1-1v-9.5z"/></svg>
        <span class="nav-label">开始</span>
      </router-link>
    </template>
    <template #section>
      <router-link
        v-for="kb in data.knowledgeBases || []"
        :key="kb.kbSlug"
        :to="`/${kb.kbSlug}`"
      >
        <svg class="nav-ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"><path d="M12 6.2c-1.7-1.1-3.8-1.6-6.5-1.4v13.2c2.7-.2 4.8.3 6.5 1.4 1.7-1.1 3.8-1.6 6.5-1.4V4.8c-2.7-.2-4.8.3-6.5 1.4z"/><path d="M12 6.2v13.2"/></svg>
        <span class="nav-label">{{ kb.title }}</span>
      </router-link>
      <div v-if="!(data.knowledgeBases || []).length" class="muted" style="padding:8px 10px;font-size:12px">暂无知识库</div>
    </template>

    <p v-if="error" class="error">{{ error }}</p>
    <p v-else-if="loading" class="muted">加载中…</p>
    <div v-else class="kb-grid">
      <article
        v-for="kb in data.knowledgeBases || []"
        :key="kb.kbSlug"
        class="kb-card"
        @click="$router.push(`/${kb.kbSlug}`)"
      >
        <div class="kb-card-hd">
          <svg class="book-ico" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.6"><path d="M12 6.2c-1.7-1.1-3.8-1.6-6.5-1.4v13.2c2.7-.2 4.8.3 6.5 1.4 1.7-1.1 3.8-1.6 6.5-1.4V4.8c-2.7-.2-4.8.3-6.5 1.4z"/><path d="M12 6.2v13.2"/></svg>
          <span class="kb-card-title">{{ kb.title }}</span>
        </div>
        <div v-for="doc in recentOf(kb)" :key="doc.path || doc.docSlug" class="kb-card-doc">
          <span>{{ doc.title }}</span>
          <span>{{ formatTime(doc.updatedAt) }}</span>
        </div>
      </article>
    </div>
    <p v-if="!loading && !error && !(data.knowledgeBases || []).length" class="muted">暂无知识库</p>
  </VisitorShell>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import VisitorShell from '../components/VisitorShell.vue'
import { api } from '../api'
import { formatTime } from '../util'

const data = reactive({ knowledgeBases: [], recentDocuments: [] })
const loading = ref(true)
const error = ref('')

function recentOf(kb) {
  if (Array.isArray(kb.recentDocuments) && kb.recentDocuments.length) {
    return kb.recentDocuments.slice(0, 3)
  }
  return (data.recentDocuments || []).filter(d => d.kbSlug === kb.kbSlug).slice(0, 3)
}

onMounted(async () => {
  try {
    const res = await api('/api/public/home')
    data.knowledgeBases = res.knowledgeBases || []
    data.recentDocuments = res.recentDocuments || []
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})
</script>
