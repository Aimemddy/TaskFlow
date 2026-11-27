<script setup>
import TaskItem from "./TaskItem.vue";

defineProps({
  tasks: {
    type: Array,
    required: true,
  },
  loading: {
    type: Boolean,
    default: false,
  },
  error: {
    type: String,
    default: "",
  },
  status: {
    type: String,
    default: "all",
  },
  editingId: {
    type: Number,
    default: null,
  },
  savingId: {
    type: Number,
    default: null,
  },
  updatingId: {
    type: Number,
    default: null,
  },
  deletingId: {
    type: Number,
    default: null,
  },
});

const emit = defineEmits(["toggle", "edit", "cancel", "save", "delete", "detail"]);
</script>

<template>
  <section class="list-area" aria-live="polite">
    <p v-if="loading" class="state">正在加载任务…</p>

    <p v-else-if="tasks.length === 0 && !error" class="state">
      {{
        status === "all"
          ? "还没有任务，从下面添加第一条。"
          : "当前筛选下没有任务。"
      }}
    </p>

    <ul v-else-if="tasks.length > 0" class="task-list">
      <TaskItem
        v-for="task in tasks"
        :key="task.id"
        :task="task"
        :editing="editingId === task.id"
        :saving="savingId === task.id"
        :updating="updatingId === task.id"
        :deleting="deletingId === task.id"
        @toggle="(t, e) => emit('toggle', t, e)"
        @edit="(t) => emit('edit', t)"
        @cancel="emit('cancel')"
        @save="(t, title) => emit('save', t, title)"
        @delete="(t) => emit('delete', t)"
        @detail="(t) => emit('detail', t)"
      />
    </ul>
  </section>
</template>

<style scoped>
.list-area {
  margin-top: 28px; /* 与上方错误条/筛选区拉开较大间距，划分内容区 */
}

/* 空状态与加载状态文字 */
.state {
  margin: 0; /* 清默认外边距 */
  padding: 24px 0; /* 上下 24px 留白，让单行文字不贴边 */
  font-size: 14px; /* 正文级字号 */
  color: var(--ink-soft); /* 弱化颜色，说明这是提示而非内容 */
  text-align: center; /* 居中，短句居中更平衡 */
}

/* 任务列表：grid + gap 一行搞定项间距 */
.task-list {
  display: grid; /* 用网格布局，只为一维排列，但能用 gap */
  gap: 10px; /* 项与项间距：布局级间距，无首尾多余外边距问题 */
  margin: 0; /* 清掉 ul 默认外边距 */
  padding: 0; /* 清掉 ul 默认缩进 */
  list-style: none; /* 去掉默认圆点，纯当容器使用 */
}
</style>
