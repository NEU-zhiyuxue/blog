import { Node, mergeAttributes } from '@tiptap/core'
import { VueNodeViewRenderer } from '@tiptap/vue-3'
import katex from 'katex'
import MathView from './MathView.vue'

function mathNode(name, tag, display) {
  return Node.create({
    name,
    group: display ? 'block' : 'inline',
    inline: !display,
    atom: true,
    draggable: display,
    addAttributes() {
      return {
        latex: {
          default: '',
          parseHTML: element => element.getAttribute('data-latex') || '',
          renderHTML: attributes => ({ 'data-latex': attributes.latex || '' })
        }
      }
    },
    parseHTML() {
      return [{ tag: `${tag}[data-type="${name}"]` }]
    },
    renderHTML({ HTMLAttributes }) {
      return [tag, mergeAttributes(HTMLAttributes, { 'data-type': name, class: display ? 'math-block' : 'math-inline' })]
    },
    addNodeView() {
      return VueNodeViewRenderer(MathView)
    }
  })
}

export const MathBlock = mathNode('mathBlock', 'div', true)
export const MathInline = mathNode('mathInline', 'span', false)

export function paintMath(root) {
  if (!root) return
  root.querySelectorAll('[data-latex]').forEach(el => {
    const display = el.getAttribute('data-type') === 'mathBlock'
    el.innerHTML = katex.renderToString(el.getAttribute('data-latex') || '', { throwOnError: false, displayMode: display })
  })
}
