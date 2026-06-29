<!-- App.vue：根组件 -->
<!-- router-view 是 Vue Router 提供的"路由出口"组件，根据当前 URL 显示对应路由的组件 -->
<template>
  <router-view />
</template>

<!-- 全局样式（不带 scoped，会影响整个应用） -->
<!-- * 通配符：把所有元素的 margin/padding 清零（CSS reset 的常见做法） -->
<style>
* { box-sizing: border-box; margin: 0; padding: 0; }
html, body, #app { width: 100%; height: 100%; }              /* 让根节点占满整个视口 */
body { font-family: 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif; font-size: 16px; color: #333; background: #f0f2f5; }
</style>