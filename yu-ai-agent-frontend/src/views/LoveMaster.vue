<template>
  <div class="love-master-container">
    <!-- 顶部导航栏 -->
    <div class="header">
      <div class="back-button" @click="goBack">返回</div>
      <h1 class="title">AI 恋爱大师</h1>
      <div class="chat-id">会话: {{ chatId }}</div>      <!-- 显示当前会话 ID -->
    </div>
    <!-- 内容区：复用 ChatRoom 组件 -->
    <div class="content">
      <!-- 把响应式数据传给 ChatRoom，监听 send-message 事件 -->
      <ChatRoom :messages="messages" :connection-status="connectionStatus" @send-message="sendMessage" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
// 复用 ChatRoom 组件（不用重复写聊天界面）
import ChatRoom from '@/components/ChatRoom.vue'
// 后端 SSE 接口封装
import { chatWithLoveApp } from '@/api'

const router = useRouter()
const messages = ref([])                                  // 消息数组
const chatId = ref('')                                    // 当前会话 ID（决定走哪段记忆）
const connectionStatus = ref('disconnected')              // 连接状态
let eventSource = null                                    // EventSource 实例（要保存以便手动 close）

// 生成一个随机会话 ID（同一个 chatId 才能延续多轮对话记忆）
// toString(36) 把数字转成 36 进制（字母+数字），substring(2,10) 取 8 位
const generateChatId = () => 'love_' + Math.random().toString(36).substring(2, 10)
// 工具函数：往消息数组里追加一条
const addMessage = (content, isUser) => messages.value.push({ content, isUser, time: Date.now() })

// 发送消息（ChatRoom 会通过 emit 触发）
const sendMessage = (message) => {
  addMessage(message, true)                               // 1. 先把用户消息加进去（isUser=true）
  if (eventSource) eventSource.close()                    // 2. 如果上一条还在流，关掉

  const aiMessageIndex = messages.value.length            // 3. 记下"AI 即将回复"这条消息的位置
  addMessage('', false)                                  // 4. 占位：先放一条空消息（流式时往里追加内容）
  connectionStatus.value = 'connecting'

  // 5. 调后端 SSE 接口，返回 EventSource
  eventSource = chatWithLoveApp(message, chatId.value)
  eventSource.onmessage = (event) => {
    const data = event.data
    if (data && data !== '[DONE]') {
      // 流式追加：把新收到的内容拼到"AI 即将回复"那条消息上
      if (aiMessageIndex < messages.value.length) {
        messages.value[aiMessageIndex].content += data
      }
    }
    if (data === '[DONE]') {                              // 后端发的结束标志
      connectionStatus.value = 'disconnected'
      eventSource.close()
    }
  }
  eventSource.onerror = (error) => {
    console.error('SSE Error:', error)
    connectionStatus.value = 'error'
    eventSource.close()
  }
}

const goBack = () => router.push('/')

// 组件挂载时生成新的 chatId，并发一条欢迎语
onMounted(() => {
  chatId.value = generateChatId()
  addMessage('欢迎来到 AI 恋爱大师，请告诉我你的恋爱问题，我会尽力给予帮助和建议。', false)
})

// 组件卸载时关掉 EventSource，避免内存泄漏
onBeforeUnmount(() => { if (eventSource) eventSource.close() })
</script>

<style scoped>
.love-master-container { min-height: 100vh; background: #fff9f9; display: flex; flex-direction: column; }
.header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 16px 24px; background: #ff6b8b; color: white;  /* 粉红色：恋爱主题 */
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.back-button { cursor: pointer; }
.back-button:hover { opacity: 0.8; }                       /* hover 半透明：视觉反馈 */
.back-button::before { content: '← '; margin-right: 4px; }  /* CSS 伪元素：在"返回"前面加个箭头 */
.title { font-size: 20px; font-weight: bold; margin: 0; }
.chat-id { font-size: 14px; opacity: 0.8; }                /* 会话 ID 浅色显示 */
.content { flex: 1; padding: 16px; }
</style>