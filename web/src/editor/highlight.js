import { common, createLowlight } from 'lowlight'
import { Plugin, PluginKey } from '@tiptap/pm/state'
import { Decoration, DecorationSet } from '@tiptap/pm/view'

export const lowlight = createLowlight(common)

const alias = { html: 'xml', shell: 'bash', md: 'markdown' }

function languageOf(name) {
  if (!name || name === 'plaintext') return ''
  if (lowlight.registered(name)) return name
  const next = alias[name]
  if (next && lowlight.registered(next)) return next
  return ''
}

function flatten(nodes, classes, out) {
  for (const node of nodes || []) {
    if (node.type === 'text') {
      out.push({ text: node.value, classes })
    } else if (node.type === 'element') {
      const next = classes.concat(node.properties?.className || [])
      flatten(node.children, next, out)
    }
  }
}

export function highlightPlugin(nodeName) {
  return new Plugin({
    key: new PluginKey('codeHighlight'),
    state: {
      init(_, { doc }) {
        return decorations(doc, nodeName)
      },
      apply(tr, set) {
        if (!tr.docChanged) return set.map(tr.mapping, tr.doc)
        return decorations(tr.doc, nodeName)
      }
    },
    props: {
      decorations(state) {
        return this.getState(state)
      }
    }
  })
}

function decorations(doc, nodeName) {
  const found = []
  doc.descendants((node, pos) => {
    if (node.type.name !== nodeName || !node.textContent) return
    const language = languageOf(node.attrs.language)
    if (!language) return
    const tree = lowlight.highlight(language, node.textContent)
    const parts = []
    flatten(tree.children, [], parts)
    let from = pos + 1
    for (const part of parts) {
      const to = from + part.text.length
      if (part.classes.length) {
        found.push(Decoration.inline(from, to, { class: part.classes.join(' ') }))
      }
      from = to
    }
  })
  return DecorationSet.create(doc, found)
}

export function paintCodeBlocks(root) {
  if (!root) return
  root.querySelectorAll('pre[data-language]').forEach(pre => {
    if (pre.closest('.code-frame')) return
    const code = pre.querySelector('code')
    if (!code) return
    const language = pre.getAttribute('data-language') || 'plaintext'
    const title = (pre.getAttribute('data-title') || '').trim()
    const frame = document.createElement('div')
    frame.className = 'code-frame'
    const bar = document.createElement('div')
    bar.className = 'code-frame-bar'
    const label = document.createElement('span')
    label.className = 'code-frame-label'
    label.textContent = title ? `${title}  ${language}` : language
    const btn = document.createElement('button')
    btn.type = 'button'
    btn.className = 'code-frame-copy'
    btn.title = '复制'
    btn.innerHTML = '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="1.6"><rect x="8" y="8" width="12" height="12" rx="1.5"/><path d="M4 16V5a1 1 0 0 1 1-1h11"/></svg>'
    btn.addEventListener('click', async () => {
      const text = code.innerText || code.textContent || ''
      try {
        await navigator.clipboard.writeText(text)
        btn.classList.add('copied')
        setTimeout(() => btn.classList.remove('copied'), 1200)
      } catch (_) {}
    })
    bar.appendChild(label)
    bar.appendChild(btn)
    pre.parentNode.insertBefore(frame, pre)
    frame.appendChild(bar)
    frame.appendChild(pre)

    const hl = languageOf(language)
    if (!hl) return
    const text = code.textContent || ''
    const tree = lowlight.highlight(hl, text)
    code.replaceChildren()
    const parts = []
    flatten(tree.children, [], parts)
    for (const part of parts) {
      if (!part.classes.length) {
        code.appendChild(document.createTextNode(part.text))
        continue
      }
      const span = document.createElement('span')
      span.className = part.classes.join(' ')
      span.textContent = part.text
      code.appendChild(span)
    }
  })
}
