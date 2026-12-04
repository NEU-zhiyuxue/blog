import Image from '@tiptap/extension-image'
import { mergeAttributes } from '@tiptap/core'
import { VueNodeViewRenderer } from '@tiptap/vue-3'
import ImageView from './ImageView.vue'

export const DocImage = Image.extend({
  group: 'block',
  inline: false,
  draggable: true,
  addAttributes() {
    return {
      ...this.parent?.(),
      width: {
        default: null,
        parseHTML: element => element.getAttribute('width'),
        renderHTML: attributes => attributes.width ? { width: attributes.width } : {}
      },
      height: {
        default: null,
        parseHTML: element => element.getAttribute('height'),
        renderHTML: attributes => attributes.height ? { height: attributes.height } : {}
      },
      align: {
        default: 'center',
        parseHTML: element => element.getAttribute('data-align') || 'center',
        renderHTML: attributes => ({ 'data-align': attributes.align || 'center' })
      },
      href: {
        default: null,
        parseHTML: element => element.getAttribute('data-href'),
        renderHTML: attributes => attributes.href ? { 'data-href': attributes.href } : {}
      },
      rotate: {
        default: 0,
        parseHTML: element => Number(element.getAttribute('data-rotate') || 0),
        renderHTML: attributes => Number(attributes.rotate) ? { 'data-rotate': String(attributes.rotate) } : {}
      }
    }
  },
  renderHTML({ node, HTMLAttributes }) {
    const attrs = { ...HTMLAttributes }
    const rot = Number(node.attrs.rotate || 0)
    if (rot) attrs.style = `transform:rotate(${rot}deg)`
    const img = ['img', mergeAttributes(this.options.HTMLAttributes, attrs)]
    const href = node.attrs.href
    if (!href) return img
    return ['a', { href, target: '_blank', rel: 'noopener noreferrer' }, img]
  },
  addNodeView() {
    return VueNodeViewRenderer(ImageView)
  }
})
