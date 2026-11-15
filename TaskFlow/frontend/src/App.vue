<script setup>
import TaskListView from "./views/TaskListView.vue";
</script>

<template>
  <main class="app">
    <TaskListView />
  </main>
</template>

<style scoped>
/* 整张卡片容器：宽度钳制 + 毛玻璃 + 大圆角 + 弥散阴影 */
.app {
  width: min(680px, 100%); /* 最大 680px，窄屏自动缩到 100%，永不横向溢出 */
  padding: 46px 46px 30px; /* 上/左右 46px，底部 30px：底部留白略少，视觉重心上移 */
  background: rgba(255, 253, 249, 0.92); /* 半透明米白：为 backdrop-filter 提供透光前提 */
  border: 1px solid rgba(234, 223, 211, 0.95); /* 极浅暖色描边，替代生硬的深色边框 */
  border-radius: 30px; /* 超大圆角：卡片“柔和”气质的主要来源 */
  box-shadow: var(--shadow); /* 大范围低透明度弥散阴影，让卡片像浮在背景上 */
  backdrop-filter: blur(8px); /* 磨砂玻璃：背后渐变被模糊 8px，产生层次感 */
}

@media (max-width: 560px) {
  .app {
    padding: 30px 20px 24px; /* 小屏压缩内边距，把宽度还给内容 */
    border-radius: 22px; /* 圆角随尺寸减小，避免小卡片显得笨重 */
  }
}
</style>
