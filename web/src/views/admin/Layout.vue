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
        <div class="topbar-right">
          <template v-if="inDoc && editing">
            <button class="btn ghost" type="button" :disabled="docChrome.saving" @click="docChrome.saveDraft()">存草稿</button>
            <button class="btn" type="button" :disabled="docChrome.saving" @click="docChrome.publish()">发布</button>
          </template>
          <template v-else-if="inDoc">
            <button class="btn ghost" type="button" :class="{ on: docChrome.demo }" @click="docChrome.toggleDemo()">{{ docChrome.demo ? '退出演示' : '演示' }}</button>
            <template v-if="docChrome.demo">
              <button class="btn ghost" type="button" :class="{ on: docChrome.tool === 'loupe' }" @click="docChrome.tool = 'loupe'">放大镜</button>
              <button class="btn ghost" type="button" :class="{ on: docChrome.tool === 'pen' }" @click="docChrome.tool = 'pen'">彩笔</button>
              <label v-if="docChrome.tool === 'pen'" class="demo-color" title="笔色">
                <input type="color" v-model="docChrome.penColor" />
              </label>
              <button v-if="docChrome.tool === 'pen'" class="btn ghost" type="button" @click="docChrome.clearInk()">清除批注</button>
            </template>
            <button class="btn" type="button" @click="docChrome.toEdit()">编辑</button>
          </template>
          <template v-else-if="inKb">
            <button class="btn ghost" type="button" @click="shareOpen = true">分享</button>
          </template>
          <button v-else-if="isHome" class="btn ghost" type="button" @click="logout">退出</button>
        </div>
      </header>
      <main class="main" :class="{ 'main-flush': inDoc }">
        <router-view />
      </main>
    </div>
    <KbShareModal
      v-if="inKb && route.params.kbId"
      :open="shareOpen"
      :kb-id="route.params.kbId"
      @close="shareOpen = false"
    />
  </div>
</template>

<script setup>
import { computed, provide, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { clearToken } from '../../api'
import logo from '../../assets/zhiyuxue.jpg'
import KbShareModal from '../../components/KbShareModal.vue'

const route = useRoute()
const router = useRouter()
const docTitle = ref('')
const sideOpen = ref(false)
const shareOpen = ref(false)
provide('adminDocTitle', docTitle)

const docChrome = reactive({
  demo: false,
  tool: 'loupe',
  penColor: '#e11d48',
  saving: false,
  toggleDemo() {},
  clearInk() {},
  toEdit() {},
  saveDraft() {},
  publish() {}
})
provide('docChrome', docChrome)

const editing = computed(() => route.name === 'admin-edit')
const inDoc = computed(() => route.name === 'admin-edit' || route.name === 'admin-read')
const inKb = computed(() => route.name === 'admin-docs' || inDoc.value)
const isHome = computed(() => route.name === 'admin-kbs')
const pageTitle = computed(() => {
  if (inDoc.value) return docTitle.value || (editing.value ? '编辑' : '文章')
  if (route.name === 'admin-kbs' || route.name === 'admin-docs') return '知识库'
  if (route.name === 'admin-comments') return '评论'
  if (route.name === 'admin-recycle') return '回收站'
  return '知识库'
})

watch(() => route.fullPath, () => {
  sideOpen.value = false
  shareOpen.value = false
})

function logout() {
  clearToken()
  router.push('/')
}
</script>
