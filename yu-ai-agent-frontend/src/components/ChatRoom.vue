<!-- Vue 3 单文件组件（SFC）：template + script + style 三段式 -->
<template>
  <!-- 整个聊天窗口 -->
  <div class="chat-container">
    <!-- 消息列表区域，ref 是 Vue 的"模板引用"，JS 里可以通过 messagesContainer.value 拿到这个 DOM -->
    <div class="chat-messages" ref="messagesContainer">
      <!-- v-for 循环渲染消息数组，:key 用 index（消息不会乱序，简单场景够用） -->
      <div v-for="(msg, index) in messages" :key="index" class="message-wrapper">
        <!-- AI 消息气泡（msg.isUser 为 false） -->
        <div v-if="!msg.isUser" class="message ai-message">
          <div class="avatar ai-avatar">AI</div>          <!-- 头像 -->
          <div class="message-bubble">
            <div class="message-content">
              {{ msg.content }}                          <!-- 显示消息内容 -->
              <!-- 打字机光标：只在"最后一条 + 正在连接"时显示 -->
              <span v-if="connectionStatus === 'connecting' && index === messages.length - 1" class="typing-indicator">▋</span>
            </div>
          </div>
        </div>
        <!-- 用户消息气泡（msg.isUser 为 true），用 v-else 避免重复判断 -->
        <div v-else class="message user-message">
          <div class="message-bubble">
            <div class="message-content">{{ msg.content }}</div>
          </div>
          <div class="avatar user-avatar">我</div>
        </div>
      </div>
    </div>

    <!-- 输入框区域 -->
    <div class="chat-input-container">
      <div class="chat-input">
        <!-- textarea 双向绑定 v-model 到 inputMessage -->
        <!-- @keydown.enter.prevent：按回车键触发 sendMessage，.prevent 阻止默认换行 -->
        <!-- :disabled：连接中禁用 -->
        <textarea
          v-model="inputMessage"
          @keydown.enter.prevent="sendMessage"
          placeholder="请输入消息..."
          class="input-box"
          :disabled="connectionStatus === 'connecting'"
        ></textarea>
        <!-- 发送按钮：连接中 或 空内容 时禁用 -->
        <button
          @click="sendMessage"
          class="send-button"
          :disabled="connectionStatus === 'connecting' || !inputMessage.trim()"
        >发送</button>
      </div>
    </div>
  </div>
</template>

<!-- script setup 是 Vue 3 的"组合式 API + setup 语法糖" -->
<!-- 不需要 export default { setup() {} }，直接写顶层代码就行 -->
<script setup>
// Vue 3 组合式 API
// ref：响应式变量（基本类型用 ref，对象用 reactive）
// watch：监听响应式数据变化
// nextTick：等 DOM 更新完再执行（异步）
// onMounted：组件挂载完成后执行（类似 React 的 useEffect）
import { ref, watch, nextTick, onMounted } from 'vue'

// 父组件传入的 props（Vue 3 + TS 写法）
// messages：聊天记录数组，元素形如 { content, isUser, time }
// connectionStatus：'disconnected' | 'connecting' | 'error'
const props = defineProps({
  messages: { type: Array, default: () => [] },
  connectionStatus: { type: String, default: 'disconnected' }
})
// 自定义事件：'send-message'，父组件监听后能拿到用户输入的内容
const emit = defineEmits(['send-message'])

// 输入框双向绑定的变量
const inputMessage = ref('')
// 消息列表 DOM 引用
const messagesContainer = ref(null)

// 发送消息
const sendMessage = () => {
  if (!inputMessage.value.trim()) return               // 空内容不发
  emit('send-message', inputMessage.value)            // 把消息通知父组件（让父组件调 API）
  inputMessage.value = ''                              // 清空输入框
}

// 滚动到底部
const scrollToBottom = async () => {
  await nextTick()                                     // 等 v-for 把新消息渲染到 DOM
  if (messagesContainer.value) {
    // scrollHeight 是整个内容高度，scrollTop 是滚动距离
    // 设成 scrollHeight 就滚到底了
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

// 监听消息数量变化（新消息来了就滚到底）
watch(() => props.messages.length, () => scrollToBottom())
// 监听消息内容变化（流式输出时内容会变，也要滚到底）
watch(() => props.messages.map(m => m.content).join(''), () => scrollToBottom())
// 组件挂载时也滚一次
onMounted(() => scrollToBottom())
</script>

<!-- scoped：CSS 只作用于当前组件，不会污染其他组件 -->
<style scoped>
.chat-container {                                       /* 整个聊天窗口 */
  display: flex;
  flex-direction: column;
  height: 70vh;                                        /* 70% 视口高度 */
  min-height: 600px;                                   /* 最小 600px，避免太矮 */
  background: #f5f5f5;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
}
.chat-messages {                                       /* 消息区域 */
  flex: 1;
  overflow-y: auto;                                    /* 内容超出可滚动 */
  padding: 16px;
  padding-bottom: 80px;                                /* 给输入框留 80px 空间，避免消息被遮 */
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 72px;             /* 绝对定位，固定到上左右下 */
}
.message-wrapper { margin-bottom: 16px; display: flex; flex-direction: column; width: 100%; }
.message { display: flex; align-items: flex-start; max-width: 85%; margin-bottom: 8px; }
.user-message { margin-left: auto; flex-direction: row; }    /* 用户消息靠右 */
.ai-message { margin-right: auto; }                          /* AI 消息靠左 */
.avatar {                                              /* 头像 */
  width: 36px; height: 36px; border-radius: 50%;      /* 圆形 */
  display: flex; align-items: center; justify-content: center;
  font-weight: bold; flex-shrink: 0;
}
.ai-avatar { background: #ff6b8b; color: white; margin-right: 8px; }
.user-avatar { background: #007bff; color: white; margin-left: 8px; }
.message-bubble { padding: 12px; border-radius: 18px; word-wrap: break-word; min-width: 100px; }
.user-message .message-bubble { background: #007bff; color: white; border-bottom-right-radius: 4px; }
.ai-message .message-bubble { background: #e9e9eb; color: #333; border-bottom-left-radius: 4px; }
.message-content { font-size: 16px; line-height: 1.5; white-space: pre-wrap; }  /* pre-wrap: 保留换行和空格 */
.chat-input-container {
  position: absolute; bottom: 0; left: 0; right: 0;
  background: white; border-top: 1px solid #e0e0e0; height: 72px;
}
.chat-input { display: flex; padding: 16px; height: 100%; align-items: center; box-sizing: border-box; }
.input-box {
  flex-grow: 1; border: 1px solid #ddd; border-radius: 20px;
  padding: 10px 16px; font-size: 16px; resize: none;   /* resize: none 禁止用户拖拽改变大小 */
  outline: none;
}
.input-box:focus { border-color: #007bff; }
.send-button {
  margin-left: 12px; background: #007bff; color: white;
  border: none; border-radius: 20px; padding: 0 20px;
  font-size: 16px; cursor: pointer; height: 40px;
}
.send-button:disabled { opacity: 0.6; cursor: not-allowed; }
.typing-indicator { display: inline-block; animation: blink 0.7s infinite; margin-left: 2px; }  /* 打字光标闪烁动画 */
@keyframes blink { 0% { opacity: 0; } 50% { opacity: 1; } 100% { opacity: 0; } }
</style>