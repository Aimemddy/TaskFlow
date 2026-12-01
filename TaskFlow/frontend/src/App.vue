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
  width: min(1180px, 100%); /* PC 端宽屏工作台，保留两侧留白 */
  min-width: 0;
  padding: 42px 48px 38px; /* 宽屏下给内容更多呼吸空间 */
  background: rgba(255, 253, 249, 0.92);
  border: 1px solid rgba(234, 223, 211, 0.95);
  border-radius: 30px;
  box-shadow: var(--shadow);
  backdrop-filter: blur(8px);
}

@media (max-width: 960px) {
  .app {
    width: min(720px, 100%);
    padding: 34px 28px 28px;
  }
}

@media (max-width: 560px) {
  .app {
    padding: 30px 20px 24px;
    border-radius: 22px;
  }
}
</style>
