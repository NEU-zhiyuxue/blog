<template>
  <div v-if="dialogState.open" class="modal-mask" @click.self="cancel" @keydown.esc="cancel">
    <div class="modal" role="dialog">
      <div class="modal-hd">{{ dialogState.title }}</div>
      <div v-if="dialogState.mode === 'prompt'" class="modal-bd">
        <input ref="inputEl" class="input" v-model="dialogState.value" @keydown.enter="ok" />
      </div>
      <div class="modal-ft">
        <button class="btn ghost" type="button" @click="cancel">取消</button>
        <button class="btn" type="button" @click="ok">确定</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { nextTick, ref, watch } from 'vue'
import { closeDialog, dialogState } from '../dialog'

const inputEl = ref(null)

watch(() => dialogState.open, async (open) => {
  if (!open || dialogState.mode !== 'prompt') return
  await nextTick()
  inputEl.value?.focus()
  inputEl.value?.select()
})

function cancel() {
  closeDialog(dialogState.mode === 'confirm' ? false : null)
}

function ok() {
  closeDialog(dialogState.mode === 'confirm' ? true : dialogState.value)
}
</script>
