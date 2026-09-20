import { reactive } from 'vue'

export const dialogState = reactive({
  open: false,
  mode: 'confirm',
  title: '',
  value: '',
  resolve: null
})

function open(state) {
  if (dialogState.resolve) dialogState.resolve(dialogState.mode === 'confirm' ? false : null)
  dialogState.mode = state.mode
  dialogState.title = state.title
  dialogState.value = state.value || ''
  dialogState.open = true
  return new Promise(resolve => {
    dialogState.resolve = resolve
  })
}

export function confirmDialog(title) {
  return open({ mode: 'confirm', title })
}

export function promptDialog(title, value = '') {
  return open({ mode: 'prompt', title, value })
}

export function closeDialog(result) {
  const resolve = dialogState.resolve
  dialogState.open = false
  dialogState.resolve = null
  if (resolve) resolve(result)
}
