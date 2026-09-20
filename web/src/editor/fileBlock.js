import { Node, mergeAttributes } from '@tiptap/core'
import { VueNodeViewRenderer } from '@tiptap/vue-3'
import FileBlockView from './FileBlockView.vue'
import { formatSize } from './formatSize'

function attrsOf(el) {
  return {
    href: el.getAttribute('href') || el.getAttribute('data-href') || '',
    filename: el.getAttribute('data-filename') || '',
    size: Number(el.getAttribute('data-size') || 0),
    mode: el.getAttribute('data-mode') === 'card' ? 'card' : 'title'
  }
}

export const FileBlock = Node.create({
  name: 'fileBlock',
  group: 'block',
  atom: true,
  draggable: true,
  priority: 1000,
  addAttributes() {
    return {
      href: { default: '' },
      filename: { default: '' },
      size: { default: 0 },
      mode: { default: 'title' }
    }
  },
  parseHTML() {
    return [
      { tag: 'a[data-file-block]', getAttrs: attrsOf },
      { tag: 'div[data-file-block]', getAttrs: attrsOf }
    ]
  },
  renderHTML({ HTMLAttributes }) {
    const mode = HTMLAttributes.mode === 'card' ? 'card' : 'title'
    const href = HTMLAttributes.href || ''
    const filename = HTMLAttributes.filename || '文件'
    const size = HTMLAttributes.size || 0
    const sizeText = formatSize(size)
    const children = [
      ['span', { class: 'file-ico' }, 'FILE'],
      ['span', { class: 'file-name' }, filename]
    ]
    if (sizeText) children.push(['span', { class: 'file-size' }, sizeText])
    children.push(['a', { class: 'file-dl', href, target: '_blank', rel: 'noopener noreferrer' }, '↓'])
    return ['div', mergeAttributes({
      'data-file-block': '',
      'data-mode': mode,
      'data-href': href,
      'data-filename': filename,
      'data-size': String(size),
      class: mode === 'card' ? 'file-card' : 'file-title'
    }), ...children]
  },
  addNodeView() {
    return VueNodeViewRenderer(FileBlockView)
  }
})
