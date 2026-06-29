import axios from 'axios'

const API_BASE_URL = import.meta.env.DEV
  ? 'http://localhost:8123/api'
  : '/api'

const request=axios.create({
  baseURL:API_BASE_URL,
  timeout:60000
})

export const connectSSE = (url, params, onMessage, onError) => {
  // 把 params 对象序列化成 URL 查询字符串（key=value&key=value）
  // encodeURIComponent 防止中文 / 特殊字符报错
  const queryString = Object.keys(params)
    .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
    .join('&')

  const fullUrl = `${API_BASE_URL}${url}?${queryString}`
  // EventSource 是浏览器原生 API，自动处理 SSE 协议
  const eventSource = new EventSource(fullUrl)

  // 每收到一段数据就调 onMessage
  // 约定：后端发 '[DONE]' 表示流结束
  eventSource.onmessage = event => {
    if (event.data === '[DONE]') {
      if (onMessage) onMessage('[DONE]')
    } else {
      if (onMessage) onMessage(event.data)
    }
  }

  // 出错时调 onError，并主动关闭连接（否则 EventSource 会自动重连）
  eventSource.onerror = error => {
    if (onError) onError(error)
    eventSource.close()
  }

  return eventSource                                          // 返回实例，让调用方可以手动 close()
}

/**
 * AI 恋爱大师聊天（SSE）
 * 封装好的接口：参数语义化
 */
export const chatWithLoveApp = (message, chatId) => {
  return connectSSE('/ai/love_app/chat/sse', { message, chatId })
}

// 默认导出（用于整体 import）
export default {
  chatWithLoveApp
}