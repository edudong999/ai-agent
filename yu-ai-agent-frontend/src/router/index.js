// Vue Router 4 引入方式
// createRouter：创建路由实例
// createWebHistory：使用 HTML5 History 模式（URL 不带 #，最常见的方式）
import { createRouter, createWebHistory } from 'vue-router'

// 路由表：每个对象是一条路由规则
//   path：浏览器 URL 路径
//   name：路由名（编程式跳转时用）
//   component：懒加载组件（() => import(...)）——首次访问才加载，提升首屏速度
//   meta：自定义元信息（如 title、auth），可在路由守卫里读取
const routes = [
  {
    path: '/',                                            // 根路径
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页 - AI 智能体' }
  },
  {
    path: '/love-master',
    name: 'LoveMaster',
    component: () => import('@/views/LoveMaster.vue'),
    meta: { title: 'AI 恋爱大师' }
  }
]

const router = createRouter({
  history: createWebHistory(),                            // HTML5 History 模式
  routes                                                 // 把路由表挂上去
})

// 全局前置守卫：每次路由跳转前执行
// 用途：这里简单做了个动态修改页面标题（读 meta.title 写到 document.title）
//   更多用法：登录鉴权、权限控制、埋点等
router.beforeEach((to, from, next) => {
  if (to.meta.title) {
    document.title = to.meta.title
  }
  next()                                                  // 必须调用 next()，否则路由不会跳转
})

export default router