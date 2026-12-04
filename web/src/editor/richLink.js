import { Node } from '@tiptap/core'
import { VueNodeViewRenderer } from '@tiptap/vue-3'
import RichLinkView from './RichLinkView.vue'

function attrsOf(el) {
  return {
    href: el.getAttribute('href') || el.getAttribute('data-href') || '',
    label: el.getAttribute('data-label') || el.textContent || '',
    mode: el.getAttribute('data-mode') || 'title'
  }
}

export const RichLink = Node.create({
  name: 'richLink',
  group: 'block',
  atom: true,
  draggable: true,
  addAttributes() {
    return {
      href: { default: '' },
      label: { default: '' },
      mode: { default: 'title' }
    }
  },
  parseHTML() {
    return [
      { tag: 'a[data-rich-link]', getAttrs: attrsOf },
      { tag: 'div[data-rich-link]', getAttrs: attrsOf }
    ]
  },
  renderHTML({ HTMLAttributes }) {
    const mode = HTMLAttributes.mode || 'title'
    const href = HTMLAttributes.href || ''
    const label = HTMLAttributes.label || href
    if (mode === 'card') {
      let title = label
      if (!title || title === href) {
        try { title = new URL(href).hostname } catch { title = href || '链接' }
      }
      return ['a', {
        'data-rich-link': '',
        'data-mode': 'card',
        'data-label': label,
        class: 'link-card',
        href,
        target: '_blank',
        rel: 'noopener noreferrer'
      }, ['span', { class: 'link-card-ico' }], ['span', { class: 'link-card-text' },
        ['span', { class: 'link-card-title' }, title],
        ['span', { class: 'link-card-sub' }, href]
      ]]
    }
    if (mode === 'embed') {
      return ['div', {
        'data-rich-link': '',
        'data-mode': 'embed',
        'data-href': href,
        'data-label': label,
        class: 'rich-embed'
      }, ['iframe', { src: href, title: label }]]
    }
    return ['a', {
      'data-rich-link': '',
      'data-mode': mode,
      'data-label': label,
      class: 'rich-title',
      href,
      target: '_blank',
      rel: 'noopener noreferrer'
    }, label]
  },
  addNodeView() {
    return VueNodeViewRenderer(RichLinkView)
  }
})
