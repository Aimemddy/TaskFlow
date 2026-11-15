<script setup>
import { computed, onMounted, ref } from "vue";
import { createTask, deleteTask, getTasks, updateStatus, updateTitle } from "./api/taskApi";
import TaskItem from "./components/TaskItem.vue";

const tasks = ref([]);
const newTitle = ref("");
const loading = ref(false);
const creating = ref(false);
const error = ref("");
const updatingId = ref(null);
const editingId = ref(null);
const savingId = ref(null);
const deletingId = ref(null);

const status = ref("all");
const filterOptions = [
  { value: "all", label: "全部" },
  { value: "active", label: "未完成" },
  { value: "completed", label: "已完成" },
];

const pendingCount = computed(
  () => tasks.value.filter((task) => !task.completed).length
);

async function loadTasks() {
  loading.value = true;
  error.value = "";

  try {
    const response = await getTasks(status.value);
    // 后端按创建时间升序返回，新任务追加到末尾
    tasks.value = response.data;
  } catch (e) {
    error.value = "加载任务失败，请确认后端已启动";
    console.error(e);
  } finally {
    loading.value = false;
  }
}

function changeFilter(value) {
  if (status.value === value) return;

  status.value = value;
  loadTasks();
}

async function handleCreate() {
  const title = newTitle.value.trim();

  if (!title) {
    error.value = "任务标题不能为空";
    return;
  }

  if (title.length > 200) {
    error.value = "任务标题长度不能超过 200 个字符";
    return;
  }

  creating.value = true;
  error.value = "";

  try {
    const response = await createTask(title);
    if (status.value !== "completed") {
      tasks.value.push(response.data);
    }
    newTitle.value = "";
  } catch (e) {
    error.value = e.response?.data?.message || "创建任务失败，请稍后重试";
    console.error(e);
  } finally {
    creating.value = false;
  }
}

function startEdit(task) {
  editingId.value = task.id;
  error.value = "";
}

function cancelEdit() {
  editingId.value = null;
  error.value = "";
}

async function saveTitle(task, title) {
  const normalized = (title ?? "").trim();

  if (!normalized) {
    error.value = "任务标题不能为空";
    return;
  }

  if (normalized.length > 200) {
    error.value = "任务标题长度不能超过 200 个字符";
    return;
  }

  savingId.value = task.id;
  error.value = "";

  try {
    const response = await updateTitle(task.id, normalized);
    tasks.value = tasks.value.map((t) =>
      t.id === task.id ? response.data : t
    );
    editingId.value = null;
  } catch (e) {
    error.value = e.response?.data?.message || "修改标题失败，请稍后重试";
    console.error(e);
  } finally {
    savingId.value = null;
  }
}

async function handleUpdate(task, event) {
  if (updatingId.value !== null) return;

  updatingId.value = task.id;
  error.value = "";

  try {
    const response = await updateStatus(task.id, !task.completed);
    const updated = response.data;

    if (
      (status.value === "active" && updated.completed) ||
      (status.value === "completed" && !updated.completed)
    ) {
      tasks.value = tasks.value.filter((t) => t.id !== task.id);
    } else {
      tasks.value = tasks.value.map((t) =>
        t.id === task.id ? updated : t
      );
    }
  } catch (e) {
    if (event) {
      event.target.checked = task.completed;
    }
    error.value = e.response?.data?.message || "更新任务失败，请稍后重试";
    console.error(e);
  } finally {
    updatingId.value = null;
  }
}

async function handleDelete(task) {
  if (deletingId.value !== null) return;

  const confirmed = window.confirm(`确定删除「${task.title}」吗？`);
  if (!confirmed) return;

  deletingId.value = task.id;
  error.value = "";

  try {
    await deleteTask(task.id);
    tasks.value = tasks.value.filter((t) => t.id !== task.id);
  } catch (e) {
    error.value = e.response?.data?.message || "删除任务失败，请稍后重试";
    console.error(e);
  } finally {
    deletingId.value = null;
  }
}

onMounted(loadTasks);
</script>

<template>
  <main class="app">
    <header class="app-header">
      <p class="eyebrow">Personal tasks</p>
      <h1>TaskFlow</h1>
      <p class="subtitle">把今天要做的事，安静地放在这里。</p>
      <p v-if="!loading && !error" class="summary">
        共 {{ tasks.length }} 条
        <span class="summary-dot">·</span>
        未完成 {{ pendingCount }} 条
      </p>
    </header>

    <div class="filters" role="group" aria-label="任务筛选">
      <button
        v-for="filter in filterOptions"
        :key="filter.value"
        type="button"
        class="filter-btn"
        :class="{ active: status === filter.value }"
        :aria-pressed="status === filter.value"
        @click="changeFilter(filter.value)"
      >
        {{ filter.label }}
      </button>
    </div>

    <p v-if="error" class="error" role="alert">
      {{ error }}
    </p>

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
          @toggle="handleUpdate"
          @edit="startEdit"
          @cancel="cancelEdit"
          @save="saveTitle"
          @delete="handleDelete"
        />
      </ul>
    </section>

    <form class="task-form" @submit.prevent="handleCreate">
      <input
        v-model="newTitle"
        type="text"
        maxlength="200"
        placeholder="写下一条任务…"
        aria-label="任务标题"
        autocomplete="off"
        :disabled="creating"
      />
      <button type="submit" :disabled="creating">
        {{ creating ? "添加中…" : "添加" }}
      </button>
    </form>

    <p class="footnote">TaskFlow · 个人任务管理</p>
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

.app-header {
  text-align: left; /* 标题区整体左对齐，与卡片左边缘形成稳定基线 */
}

/* 眉题：小字号 + 大字距 + 全大写，杂志式分类标签 */
.eyebrow {
  margin: 0 0 12px; /* 清掉默认外边距，只留下方 12px 与主标题拉开距离 */
  font-size: 11px; /* 极小字号，不抢主标题注意力 */
  font-weight: 700; /* 加粗，弥补小字号带来的视觉重量不足 */
  letter-spacing: 0.2em; /* 字距 = 字号的 20%，小字必须放开才透气 */
  text-transform: uppercase; /* 强制大写，源码不必手动改成 PERSONAL TASKS */
  color: var(--apricot-deep); /* 深杏色，作为整套暖色调的点睛色 */
}

/* 主标题：响应式字号 + 负字距，大字收紧 */
h1 {
  margin: 0; /* 清默认外边距，间距完全由其他元素控制 */
  font-family: var(--font-display); /* 衬线字体，与正文无衬线形成对比，提升气质 */
  font-size: clamp(42px, 7vw, 56px); /* 三档钳制：最小 42px，理想 7% 视口宽，最大 56px */
  font-weight: 500; /* 中等字重，衬线体过粗会显笨重 */
  line-height: 1.05; /* 行高仅 1.05 倍，大标题紧凑有力 */
  letter-spacing: -0.035em; /* 负字距让大字符贴合，现代 UI 常用手法 */
  color: var(--ink); /* 深暖灰，比纯黑柔和 */
}

/* 副标题：正文行距，宽松易读 */
.subtitle {
  margin: 14px 0 0; /* 只留上方 14px，与主标题形成紧凑分组 */
  font-size: 15px; /* 略大于正文，作为次级信息 */
  line-height: 1.7; /* 正文行距放宽，与标题的 1.05 形成对比 */
  color: var(--ink-soft); /* 浅暖灰，弱化层级 */
}

/* 统计胶囊：inline-flex 只包裹内容，不撑满整行 */
.summary {
  display: inline-flex; /* 横向排布且宽度自适应内容 */
  gap: 8px; /* 统一控制“文字—圆点—文字”的间距，免写 margin */
  align-items: center; /* 垂直居中，圆点与文字基线对齐 */
  margin: 20px 0 0; /* 上方 20px 与副标题拉开段落 */
  padding: 7px 12px; /* 左右略宽于上下，胶囊形态更自然 */
  font-size: 12px; /* 辅助信息字号 */
  letter-spacing: 0.02em; /* 轻微放开字距，小字更清晰 */
  color: var(--ink-soft); /* 次要文字色 */
  background: var(--surface-soft); /* 比卡片底色略深的软背景，形成“块”感 */
  border: 1px solid var(--line); /* 浅描边强化边界 */
  border-radius: 999px; /* 超过高度一半的圆角被裁为半圆 → 完美胶囊 */
}

.summary-dot {
  color: var(--line-strong); /* 分隔圆点用更深的线色，弱于文字但可辨识 */
}

/* 筛选组外框：内边距 + 底色，形成“凹槽”，子按钮透明悬浮其上 */
.filters {
  display: inline-flex; /* 横向排列，宽度只包内容 */
  gap: 4px; /* 按钮之间 4px 缝隙 */
  margin-top: 18px; /* 与统计胶囊保持段落间距 */
  padding: 4px; /* 四周 4px 凹槽，选中按钮填色后像滑块 */
  background: var(--surface-soft); /* 凹槽底色，与按钮默认透明形成对比 */
  border: 1px solid var(--line); /* 浅描边界定筛选区域 */
  border-radius: 999px; /* 胶囊外形 */
}

/* 筛选按钮：三态设计的“默认态” */
.filter-btn {
  padding: 7px 14px; /* 左右内边距大于上下，点击区域更宽 */
  font-size: 12px; /* 小字号，配合按钮组整体轻量感 */
  font-weight: 600; /* 半粗体，小字也有足够辨识度 */
  color: var(--ink-soft); /* 默认次要文字色，未选中时视觉后退 */
  background: transparent; /* 透明：露出外层凹槽底色 */
  border: none; /* 不要边框，避免与凹槽描边重复 */
  border-radius: 999px; /* 与组外框同款胶囊 */
  cursor: pointer; /* 手型光标，明确可点击 */
  transition:
    color 0.2s ease, /* 只过渡文字色，不写 all，避免无意义过渡 */
    background 0.2s ease; /* 背景色渐变，切换选中时平滑 */
}

.filter-btn:hover {
  color: var(--ink); /* 悬停文字加深，提示可交互 */
}

/* 选中态：由模板 :class="{ active: status === filter.value }" 驱动 */
.filter-btn.active {
  color: var(--apricot-deep); /* 深杏文字，选中后明显突出 */
  background: var(--apricot-wash); /* 杏色浅底，形成“滑块”填色效果 */
  box-shadow: inset 0 0 0 1px rgba(176, 107, 76, 0.12); /* 内阴影模拟描边：不占布局，切换时零位移 */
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

/* 底部新增区：flex 单行排列 + 顶部分割线划分区域 */
.task-form {
  display: flex; /* 输入框与按钮横向排列 */
  gap: 10px; /* 两者间距 10px */
  margin-top: 28px; /* 与列表区拉开较大距离 */
  padding-top: 24px; /* 分割线下方留白，避免文字贴线 */
  border-top: 1px solid var(--line); /* 细分割线：暗示“上方是内容，下方是操作” */
}

/* 输入框：flex:1 撑满剩余空间 + 自定义焦点光圈 */
.task-form input {
  flex: 1; /* 占满按钮之外的所有宽度 */
  min-width: 0; /* 关键：解除 flex 子项最小宽度为内容宽度的限制，防止窄屏撑破 */
  padding: 13px 15px; /* 内边距让文字不贴边，扩大点击热区 */
  font-size: 14px; /* 正文级字号，输入可读性优先 */
  color: var(--ink); /* 输入文字用主文字色 */
  background: var(--surface); /* 比卡片底色更亮的纯表面色，突出“可输入” */
  border: 1px solid var(--line); /* 默认浅描边，安静不抢眼 */
  border-radius: 12px; /* 中等圆角，与按钮同款 */
  outline: none; /* 关掉浏览器默认蓝色焦点框，改用自定义光圈 */
  transition:
    border-color 0.2s ease, /* 焦点时描边变色平滑过渡 */
    box-shadow 0.2s ease; /* 光圈渐显，避免突兀 */
}

.task-form input::placeholder {
  color: #b5a79b; /* 占位文字更浅，与真实输入值形成明显区分 */
}

/* 焦点态：描边转杏色 + 向外 4px 光晕，与 .active 的内阴影方向相反 */
.task-form input:focus {
  border-color: var(--apricot); /* 描边变杏色，明确“当前正在编辑这里” */
  box-shadow: 0 0 0 4px rgba(217, 154, 120, 0.16); /* 外发光光圈：不占布局，无位移 */
}

/* 添加按钮：主行动色 + 悬停上浮微动效 */
.task-form button {
  flex: 0 0 auto; /* 不伸缩、不压缩，宽度由内容撑开 */
  padding: 13px 22px; /* 左右内边距更大，主按钮更醒目 */
  font-size: 14px; /* 与输入框字号一致 */
  font-weight: 600; /* 半粗体强化主行动 */
  color: #fff9f4; /* 近白暖色文字，在深底上对比充分 */
  background: var(--apricot-deep); /* 深杏主色，页面唯一高饱和块，引导视线 */
  border: none; /* 无边框，纯色块更干净 */
  border-radius: 12px; /* 与输入框圆角一致 */
  cursor: pointer; /* 手型光标 */
  transition:
    background 0.2s ease, /* 悬停背景加深平滑过渡 */
    transform 0.15s ease; /* 上浮动效，transform 不触发重排，性能更好 */
}

/* :not(:disabled) 关键：禁用状态下鼠标移入不应再变色/上浮，否则误导用户 */
.task-form button:hover:not(:disabled) {
  background: #8f4f35; /* 悬停加深，视觉反馈“按下感”前奏 */
  transform: translateY(-1px); /* 上浮 1px，轻微“抬起来”的动效 */
}

/* 禁用态（创建中）：半透明 + 禁止光标，双重信号说明“不可点” */
.task-form button:disabled {
  opacity: 0.55; /* 半透明弱化，一眼看出不可用 */
  cursor: not-allowed; /* 禁止光标，鼠标悬停直接给出否定提示 */
}

/* 页脚：低对比度小字，纯装饰性，不抢注意力 */
.footnote {
  margin: 22px 0 0; /* 上方 22px 与表单区留白 */
  font-size: 11px; /* 最小字号，退居背景层 */
  letter-spacing: 0.08em; /* 小字放开字距，提升可读性 */
  color: #b3a69b; /* 低对比浅色，刻意“弱化” */
  text-align: center; /* 居中，收束整张卡片 */
}

/* 移动端适配：560px 以下切换为纵向布局 */
@media (max-width: 560px) {
  .app {
    padding: 30px 20px 24px; /* 小屏压缩内边距，把宽度还给内容 */
    border-radius: 22px; /* 圆角随尺寸减小，避免小卡片显得笨重 */
  }

  .subtitle {
    font-size: 14px; /* 小屏副标题略缩，节省纵向空间 */
  }

  .filters {
    display: flex; /* 从 inline-flex 改为 flex，可占满整行 */
    width: 100%; /* 筛选组撑满屏幕宽度 */
  }

  .filter-btn {
    flex: 1; /* 三个按钮等分宽度，触摸目标更大更好点 */
  }

  .task-form {
    flex-direction: column; /* 输入框与按钮改为上下堆叠，避免横向挤成细缝 */
  }

  .task-form button {
    width: 100%; /* 堆叠后按钮占满整行，符合移动端操作习惯 */
  }
}
</style>