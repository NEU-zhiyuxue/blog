import CodeBlock from '@tiptap/extension-code-block'
import { mergeAttributes } from '@tiptap/core'
import { VueNodeViewRenderer } from '@tiptap/vue-3'
import CodeBlockView from './CodeBlockView.vue'
import { highlightPlugin } from './highlight'

export const YuqueCodeBlock = CodeBlock.extend({
  draggable: true,
  addAttributes() {
    return {
      ...this.parent?.(),
      language: {
        default: 'plaintext',
        parseHTML: element => element.getAttribute('data-language') || 'plaintext',
        rendered: false
      },
      title: {
        default: '',
        parseHTML: element => element.getAttribute('data-title') || '',
        rendered: false
      }
    }
  },
  renderHTML({ node, HTMLAttributes }) {
    return ['pre', mergeAttributes(this.options.HTMLAttributes, HTMLAttributes, {
      'data-language': node.attrs.language || 'plaintext',
      'data-title': node.attrs.title || ''
    }), ['code', { class: 'language-' + (node.attrs.language || 'plaintext') }, 0]]
  },
  addNodeView() {
    return VueNodeViewRenderer(CodeBlockView)
  },
  addProseMirrorPlugins() {
    return [...(this.parent?.() || []), highlightPlugin(this.name)]
  }
})
