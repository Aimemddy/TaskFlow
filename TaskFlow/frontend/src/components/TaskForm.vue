<script setup>
defineProps({
  modelValue: {
    type: String,
    default: "",
  },
  creating: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["update:modelValue", "submit"]);
</script>

<template>
  <form class="task-form" @submit.prevent="emit('submit')">
    <input
      :value="modelValue"
      type="text"
      maxlength="200"
      placeholder="写下一条任务…"
      aria-label="任务标题"
      autocomplete="off"
      :disabled="creating"
      @input="emit('update:modelValue', $event.target.value)"
    />
    <button type="submit" :disabled="creating">
      {{ creating ? "添加中…" : "添加" }}
    </button>
  </form>
</template>

<style scoped>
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

@media (max-width: 560px) {
  .task-form {
    flex-direction: column; /* 输入框与按钮改为上下堆叠，避免横向挤成细缝 */
  }

  .task-form button {
    width: 100%; /* 堆叠后按钮占满整行，符合移动端操作习惯 */
  }
}
</style>
