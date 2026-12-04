import { Node, mergeAttributes } from '@tiptap/core'
import { VueNodeViewRenderer } from '@tiptap/vue-3'
import VideoView from './VideoView.vue'

export const DocVideo = Node.create({
  name: 'video',
  group: 'block',
  atom: true,
  draggable: true,
  addAttributes() {
    return {
      src: { default: null },
      width: { default: null },
      align: { default: 'center' }
    }
  },
  parseHTML() {
    return [{
      tag: 'div[data-video-block]',
      getAttrs: el => {
        const video = el.querySelector('video')
        const width = video?.getAttribute('width') || ''
        return {
          src: video?.getAttribute('src') || '',
          width: width || null,
          align: el.getAttribute('data-align') || 'center'
        }
      }
    }]
  },
  renderHTML({ HTMLAttributes }) {
    const align = HTMLAttributes.align || 'center'
    const width = HTMLAttributes.width
    const videoAttrs = { src: HTMLAttributes.src || '', controls: 'true' }
    if (width) {
      videoAttrs.width = String(width)
      videoAttrs.style = `width:${/^\d+$/.test(String(width)) ? width + 'px' : width}`
    }
    return ['div', mergeAttributes({
      'data-video-block': '',
      'data-align': align,
      class: `doc-video align-${align}`
    }), ['video', videoAttrs]]
  },
  addNodeView() {
    return VueNodeViewRenderer(VideoView)
  }
})
