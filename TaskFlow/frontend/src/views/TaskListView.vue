<script setup>
import { onMounted, ref } from "vue";
import { getTaskById } from "../api/taskApi";
import { useTasks } from "../composables/useTasks";
import TaskDetail from "../components/TaskDetail.vue";
import TaskFilter from "../components/TaskFilter.vue";
import TaskForm from "../components/TaskForm.vue";
import TaskHeader from "../components/TaskHeader.vue";
import TaskList from "../components/TaskList.vue";

/**
 * 任务列表页：只做编排。
 * 数据与操作来自 useTasks，渲染交给四个子组件。
 */
const {
  tasks,
  status,
  loading,
  creating,
  error,
  editingId,
  savingId,
  updatingId,
  deletingId,
  filterOptions,
  pendingCount,
  loadTasks,
  changeFilter,
  create,
  startEdit,
  cancelEdit,
  saveTitle,
  toggle,
  remove,
} = useTasks();

// 输入框内容属于表单自己的状态
const newTitle = ref("");

// 详情弹窗状态：先展示列表中的数据，再用详情接口刷新
const detailTask = ref(null);
const detailLoading = ref(false);
const detailError = ref("");

async function openDetail(task) {
  detailTask.value = task;
  detailLoading.value = true;
  detailError.value = "";

  try {
    const response = await getTaskById(task.id);
    // 用户可能已经关闭弹窗或切换到另一条任务
    if (detailTask.value?.id === task.id) {
      detailTask.value = response.data;
    }
  } catch (e) {
    if (detailTask.value?.id === task.id) {
      detailError.value =
        e.response?.data?.message || "加载任务详情失败，请稍后重试";
      console.error(e);
    }
  } finally {
    if (detailTask.value?.id === task.id) {
      detailLoading.value = false;
    }
  }
}

function closeDetail() {
  detailTask.value = null;
  detailLoading.value = false;
  detailError.value = "";
}

function handleTaskUpdated(updated) {
  tasks.value = tasks.value.map((task) =>
    task.id === updated.id ? updated : task
  );
  detailTask.value = updated;
}

async function handleCreate() {
  const created = await create(newTitle.value);

  if (created) {
    newTitle.value = "";
  }
}

onMounted(loadTasks);
</script>

<template>
  <div class="workspace">
    <TaskHeader
      class="header"
      :total="tasks.length"
      :pending="pendingCount"
      :loading="loading"
      :error="error"
    />

    <TaskFilter
      class="filter"
      :status="status"
      :options="filterOptions"
      @change="changeFilter"
    />

    <section class="content">
      <p v-if="error" class="error" role="alert">
        {{ error }}
      </p>

      <TaskList
        :tasks="tasks"
        :loading="loading"
        :error="error"
        :status="status"
        :editing-id="editingId"
        :saving-id="savingId"
        :updating-id="updatingId"
        :deleting-id="deletingId"
        @toggle="toggle"
        @edit="startEdit"
        @cancel="cancelEdit"
        @save="saveTitle"
        @delete="remove"
        @detail="openDetail"
      />
    </section>

    <aside class="sidebar">
      <div class="sidebar-heading">
        <p class="sidebar-eyebrow">Capture</p>
        <h2>新建任务</h2>
      </div>

      <TaskForm v-model="newTitle" :creating="creating" @submit="handleCreate" />

      <p class="footnote">TaskFlow · 个人任务管理</p>
    </aside>
  </div>

  <TaskDetail
    v-if="detailTask"
    :task="detailTask"
    :loading="detailLoading"
    :error="detailError"
    @updated="handleTaskUpdated"
    @close="closeDetail"
  />
</template>

<style scoped>
/* 默认单列：与手机端原有阅读顺序保持一致 */
.workspace {
  display: flex;
  flex-direction: column;
  min-width: 0;
  width: 100%;
}

.header {
  order: 1;
  min-width: 0;
}

.filter {
  order: 2;
  min-width: 0;
  width: 100%;
}

.content {
  order: 3;
  display: flex;
  flex-direction: column;
  min-width: 0;
  width: 100%;
}

.sidebar {
  order: 4;
  min-width: 0;
  width: 100%;
}

.content :deep(.list-area),
.content :deep(.task-list),
.content :deep(.task-item) {
  min-width: 0;
  width: 100%;
}

.sidebar-heading {
  display: none;
}

/* PC 端：顶部品牌区 + 左侧工具区 + 右侧宽列表 */
@media (min-width: 961px) {
  .workspace {
    display: grid;
    grid-template-columns: minmax(260px, 320px) minmax(0, 1fr);
    grid-template-areas:
      "header header"
      "filter content"
      "sidebar content";
    gap: 20px 32px;
    align-items: start;
  }

  .header {
    grid-area: header;
    order: initial;
  }

  .filter {
    grid-area: filter;
    order: initial;
  }

  .content {
    grid-area: content;
    order: initial;
    gap: 16px;
  }

  .sidebar {
    grid-area: sidebar;
    order: initial;
    display: flex;
    flex-direction: column;
    gap: 16px;
    padding: 22px;
    background: var(--surface-soft);
    border: 1px solid var(--line);
    border-radius: 22px;
  }

  .sidebar-heading {
    display: block;
    padding-bottom: 2px;
  }

  .sidebar-eyebrow {
    margin: 0 0 8px;
    font-size: 10px;
    font-weight: 700;
    letter-spacing: 0.18em;
    text-transform: uppercase;
    color: var(--apricot-deep);
  }

  .sidebar-heading h2 {
    font-family: var(--font-display);
    font-size: 24px;
    font-weight: 500;
    line-height: 1.2;
    color: var(--ink);
  }

  .workspace :deep(.filters) {
    margin-top: 0;
  }

  .content :deep(.list-area) {
    margin-top: 0;
  }

  .content .error {
    margin: 0;
  }

  .sidebar :deep(.task-form) {
    flex-direction: column;
    margin-top: 0;
    padding-top: 0;
    border-top: none;
  }

  .sidebar :deep(.task-form input),
  .sidebar :deep(.task-form button) {
    width: 100%;
  }

  .footnote {
    margin-top: 0;
  }
}

/* 错误条：低饱和砖红配色，避免刺眼 */
.error {
  margin: 20px 0 0; /* 上方 20px，与筛选区拉开 */
  padding: 11px 14px; /* 内边距给文字留呼吸空间 */
  font-size: 13px; /* 提示文字字号 */
  line-height: 1.6; /* 多行报错也能舒适阅读 */
  color: var(--danger); /* 砖红文字，警示但不刺眼 */
  background: var(--danger-wash); /* 极浅红底，整条作为色块被识别 */
  border: 1px solid #ebcfc6; /* 浅红描边（全文件唯一硬编码色，可优化为变量） */
  border-radius: 12px; /* 与输入框同款圆角，保持一致性 */
}

/* 页脚：低对比度小字，纯装饰性，不抢注意力 */
.footnote {
  margin: 22px 0 0; /* 上方 22px 与表单区留白 */
  font-size: 11px; /* 最小字号，退居背景层 */
  letter-spacing: 0.08em; /* 小字放开字距，提升可读性 */
  color: #b3a69b; /* 低对比浅色，刻意“弱化” */
  text-align: center; /* 居中，收束整张卡片 */
}

/* 手机端隐藏筛选行，列表直接展示全部任务，减少横向拥挤 */
@media (max-width: 560px) {
  .filter {
    display: none;
  }
}
</style>
