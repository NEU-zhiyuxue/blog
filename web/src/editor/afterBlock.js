import { Extension } from '@tiptap/core'
import { Plugin, PluginKey } from '@tiptap/pm/state'

const blocks = new Set(['image', 'video', 'fileBlock', 'richLink', 'codeBlock', 'mathBlock'])

export const AfterBlock = Extension.create({
  name: 'afterBlock',
  addProseMirrorPlugins() {
    return [
      new Plugin({
        key: new PluginKey('afterBlock'),
        appendTransaction(transactions, _old, state) {
          if (!transactions.some(tr => tr.docChanged)) return null
          const inserts = []
          state.doc.descendants((node, pos) => {
            if (!blocks.has(node.type.name)) return
            const after = pos + node.nodeSize
            const next = state.doc.resolve(after).nodeAfter
            if (!next || !next.isTextblock) inserts.push(after)
          })
          if (!inserts.length) return null
          let tr = state.tr
          for (let i = inserts.length - 1; i >= 0; i--) {
            tr = tr.insert(inserts[i], state.schema.nodes.paragraph.create())
          }
          return tr
        }
      })
    ]
  }
})
