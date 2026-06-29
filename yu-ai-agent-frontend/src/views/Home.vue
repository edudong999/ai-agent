<template>
  <div class="home-container">
    <!-- 头部标题区 -->
    <div class="header">
      <h1>AI 智能体应用平台</h1>
      <p>探索 AI 的无限可能</p>
    </div>
    <!-- 应用卡片区（每张卡片 = 一个 AI 应用入口） -->
    <div class="apps-container">
      <!-- @click 绑定点击事件，调 navigateTo 跳路由 -->
      <div class="app-card" @click="navigateTo('/love-master')">
        <div class="app-icon">❤️</div>
        <div class="app-title">AI 恋爱大师</div>
        <div class="app-desc">智能情感顾问，帮你解答恋爱烦恼</div>
        <div class="app-button">立即体验 →</div>
      </div>
    </div>
  </div>
</template>

<script setup>
// useRouter：Vue Router 4 的钩子函数，在 setup 里调用拿到 router 实例
import { useRouter } from 'vue-router'

const router = useRouter()
// router.push(path)：编程式导航，触发路由跳转
const navigateTo = (path) => router.push(path)
</script>

<style scoped>
.home-container { min-height: 100vh; background: #f0f2f5; padding: 40px 20px; }
.header { text-align: center; margin-bottom: 40px; }
.header h1 { font-size: 2.5rem; color: #333; }
.header p { color: #666; font-size: 1.1rem; }
.apps-container { display: flex; justify-content: center; flex-wrap: wrap; gap: 30px; max-width: 800px; margin: 0 auto; }
.app-card {
  width: 320px; background: white; border-radius: 12px;
  padding: 30px; box-shadow: 0 2px 12px rgba(0,0,0,0.08);  /* 阴影：让卡片有立体感 */
  cursor: pointer;                                         /* 鼠标移上去变手型 */
  transition: transform 0.3s, box-shadow 0.3s;              /* 过渡动画（hover 时放大更平滑） */
  display: flex; flex-direction: column; align-items: center; text-align: center;
}
.app-card:hover { transform: translateY(-5px); box-shadow: 0 8px 24px rgba(0,0,0,0.12); }  /* hover 时上浮 5px + 阴影加深 */
.app-icon { font-size: 4rem; margin-bottom: 16px; }       /* emoji 图标 */
.app-title { font-size: 1.4rem; font-weight: bold; margin-bottom: 8px; color: #333; }
.app-desc { color: #666; margin-bottom: 20px; }
.app-button {
  background: #007bff; color: white; padding: 10px 24px;
  border-radius: 20px; font-size: 14px;
}
</style>