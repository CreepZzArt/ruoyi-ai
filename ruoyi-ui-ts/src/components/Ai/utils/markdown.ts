import MarkdownIt from 'markdown-it'
import DOMPurify from 'dompurify'
import hljs from 'highlight.js'

const md = new MarkdownIt({
    html: false,
    linkify: true,
    breaks: true,
    highlight(code, lang) {
        try {
            if (lang && hljs.getLanguage(lang)) {
                return `<pre class="ai-md-code-block"><code class="hljs language-${lang}">${
                    hljs.highlight(code, { language: lang }).value
                }</code></pre>`
            }
        } catch {
            // ignore
        }

        return `<pre class="ai-md-code-block"><code class="hljs">${
            md.utils.escapeHtml(code)
        }</code></pre>`
    }
})

export function renderMarkdown(content: string) {
    const rawHtml = md.render(content || '')
    return DOMPurify.sanitize(rawHtml)
}