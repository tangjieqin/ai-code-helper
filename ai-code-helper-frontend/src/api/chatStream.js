import { apiBaseURL } from './client.js'

/**
 * 通过 SSE（fetch 流式读取）调用 GET /ai/chat
 * @param {number} memoryId
 * @param {string} message
 * @param {{ onChunk: (text: string) => void, onComplete?: () => void, onError?: (err: Error) => void }} handlers
 * @param {AbortSignal} [signal]
 */
export function streamChat(memoryId, message, handlers, signal) {
  const params = new URLSearchParams({
    memoryId: String(memoryId),
    message,
  })
  const url = `${apiBaseURL}/ai/chat?${params.toString()}`

  return fetch(url, {
    method: 'GET',
    headers: {
      Accept: 'text/event-stream',
    },
    signal,
  })
    .then(async (res) => {
      if (!res.ok) {
        const text = await res.text().catch(() => '')
        throw new Error(text || `请求失败：${res.status}`)
      }
      const reader = res.body?.getReader()
      if (!reader) {
        throw new Error('无法读取响应流')
      }
      const decoder = new TextDecoder()
      let buffer = ''

      while (true) {
        const { done, value } = await reader.read()
        if (done) break
        buffer += decoder.decode(value, { stream: true })

        let idx
        while ((idx = buffer.indexOf('\n\n')) !== -1) {
          const rawEvent = buffer.slice(0, idx)
          buffer = buffer.slice(idx + 2)
          for (const line of rawEvent.split('\n')) {
            if (line.startsWith('data:')) {
              const payload = line.slice(5).replace(/^\s/, '')
              if (payload.length) handlers.onChunk(payload)
            }
          }
        }
      }

      const tail = buffer.trim()
      if (tail) {
        for (const line of tail.split('\n')) {
          if (line.startsWith('data:')) {
            const payload = line.slice(5).replace(/^\s/, '')
            if (payload.length) handlers.onChunk(payload)
          }
        }
      }

      handlers.onComplete?.()
    })
    .catch((err) => {
      if (err.name === 'AbortError') return
      handlers.onError?.(err instanceof Error ? err : new Error(String(err)))
    })
}
