<template>
  <router-link v-if="loggedIn" class="btn" to="/admin">写作</router-link>
  <router-link v-else class="btn ghost" to="/admin/login">登录</router-link>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getToken } from '../api'

const loggedIn = ref(false)
onMounted(() => {
  loggedIn.value = !!getToken()
})
</script>
