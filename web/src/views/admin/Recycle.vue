<template>
  <div>
    <div class="main-card">
      <table class="table">
        <thead>
          <tr>
            <th style="width:55%">标题</th>
            <th style="width:20%">删除时间</th>
            <th style="width:25%">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="doc in items" :key="doc.id">
            <td>{{ doc.title }}</td>
            <td class="muted">{{ formatTime(doc.deletedAt) }}</td>
            <td>
              <div style="display:flex;gap:8px">
                <button class="btn link" @click="restore(doc)">恢复</button>
                <button class="btn danger" @click="purge(doc)">彻底删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
      <p v-if="!items.length" class="muted" style="margin-top:12px">回收站为空</p>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../../api'
import { confirmDialog } from '../../dialog'
import { formatTime } from '../../util'

const items = ref([])
async function load() {
  const res = await api('/api/admin/recycle')
  items.value = res.items || []
}
async function restore(doc) {
  await api(`/api/admin/recycle/${doc.id}/restore`, { method: 'POST' })
  await load()
}
async function purge(doc) {
  if (!await confirmDialog(`彻底删除「${doc.title}」？不可恢复。`)) return
  await api(`/api/admin/recycle/${doc.id}`, { method: 'DELETE' })
  await load()
}
onMounted(load)
</script>
