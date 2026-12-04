<template>
  <div>
    <div class="page-head">
      <span></span>
      <select class="input" style="width:140px" v-model="status" @change="load">
        <option value="">全部</option>
        <option value="pending">待审核</option>
        <option value="approved">已通过</option>
        <option value="rejected">已拒绝</option>
      </select>
    </div>
    <div class="main-card">
      <table class="table">
        <thead>
          <tr>
            <th style="width:14%">作者</th>
            <th style="width:40%">内容</th>
            <th style="width:12%">状态</th>
            <th style="width:14%">时间</th>
            <th style="width:20%">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in items" :key="c.id">
            <td>{{ c.authorName }}</td>
            <td>{{ c.content }}</td>
            <td><span class="badge">{{ statusText[c.status] || c.status }}</span></td>
            <td class="muted">{{ formatTime(c.createdAt) }}</td>
            <td>
              <div style="display:flex;gap:8px">
                <button class="btn link" @click="setStatus(c, 'approved')">通过</button>
                <button class="btn link" @click="setStatus(c, 'rejected')">拒绝</button>
                <button class="btn danger" @click="remove(c)">删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
      <p v-if="!items.length" class="muted" style="margin-top:12px">暂无评论</p>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../../api'
import { confirmDialog } from '../../dialog'
import { formatTime } from '../../util'

const statusText = { pending: '待审核', approved: '已通过', rejected: '已拒绝' }
const items = ref([])
const status = ref('pending')

async function load() {
  const q = status.value ? `?status=${status.value}` : ''
  const res = await api(`/api/admin/comments${q}`)
  items.value = res.items || []
}
async function setStatus(c, s) {
  await api(`/api/admin/comments/${c.id}`, {
    method: 'PUT',
    body: JSON.stringify({ status: s })
  })
  await load()
}
async function remove(c) {
  if (!await confirmDialog('删除该评论？')) return
  await api(`/api/admin/comments/${c.id}`, { method: 'DELETE' })
  await load()
}
onMounted(load)
</script>
