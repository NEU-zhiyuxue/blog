<template>
  <div class="login-wrap">
    <form class="login-card" @submit.prevent="submit">
      <h1 style="margin:0;font-size:18px">登录</h1>
      <label class="field">用户名
        <input class="input" v-model="username" autocomplete="username" required />
      </label>
      <label class="field">密码
        <input class="input" type="password" v-model="password" autocomplete="current-password" required />
      </label>
      <p v-if="error" class="error">{{ error }}</p>
      <button class="btn" type="submit" :disabled="loading">登录</button>
    </form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api, setToken } from '../../api'

const router = useRouter()
const route = useRoute()
const username = ref('admin')
const password = ref('')
const error = ref('')
const loading = ref(false)

async function submit() {
  loading.value = true
  error.value = ''
  try {
    const res = await api('/api/admin/login', {
      method: 'POST',
      body: JSON.stringify({ username: username.value, password: password.value })
    })
    setToken(res.token)
    router.replace(route.query.redirect || '/admin')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.field { display:flex; flex-direction:column; gap:4px; font-size:12px; color:var(--muted); }
</style>
