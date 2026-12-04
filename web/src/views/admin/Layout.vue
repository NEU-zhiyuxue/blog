<template>
  <div class="shell" :class="{ 'side-open': sideOpen && !inKb }">
    <div class="side-backdrop" @click="sideOpen = false"></div>
    <aside class="side" :class="{ 'side-slot': inKb }">
      <template v-if="!inKb">
        <div class="brand">
          <img class="brand-logo" :src="logo" alt="" />
          <div class="brand-title">志于学</div>
        </div>
        <nav class="nav" @click="sideOpen = false">
          <router-link to="/admin/knowledge-bases" custom v-slot="{ href, navigate, isActive }">
            <a :href="href" :class="{ 'router-link-active': isActive || editing }" @click="navigate">知识库</a>
          </router-link>
          <router-link to="/admin/comments">评论</router-link>
          <router-link to="/admin/recycle">回收站</router-link>
        </nav>
      </template>
    </aside>
    <div class="work">
      <header class="topbar">
        <div class="topbar-left">
          <button v-if="!inKb" type="button" class="menu-btn" title="菜单" @click="sideOpen = !sideOpen">
            <svg viewBox="0 0 24 24"><path d="M4 7h16M4 12h16M4 17h16"/></svg>
          </button>
          {{ pageTitle }}
        </div>
        <button class="btn ghost" type="button" @click="logout">退出</button>
      </header>
      <main class="main" :class="{ 'main-flush': inDoc }">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, provide, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { clearToken } from '../../api'
import logo from '../../assets/zhiyuxue.jpg'

const route = useRoute()
const router = useRouter()
const docTitle = ref('')
const sideOpen = ref(false)
provide('adminDocTitle', docTitle)

const editing = computed(() => route.name === 'admin-edit')
const inDoc = computed(() => route.name === 'admin-edit' || route.name === 'admin-read')
const inKb = computed(() => route.name === 'admin-docs' || inDoc.value)
const pageTitle = computed(() => {
  if (inDoc.value) return docTitle.value || (editing.value ? '编辑' : '文章')
  if (route.name === 'admin-kbs' || route.name === 'admin-docs') return '知识库'
  if (route.name === 'admin-comments') return '评论'
  if (route.name === 'admin-recycle') return '回收站'
  return '知识库'
})

watch(() => route.fullPath, () => { sideOpen.value = false })

function logout() {
  clearToken()
  router.push('/')
}
</script>
