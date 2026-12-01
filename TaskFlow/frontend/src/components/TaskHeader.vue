<script setup>
defineProps({
  total: {
    type: Number,
    default: 0,
  },
  pending: {
    type: Number,
    default: 0,
  },
  loading: {
    type: Boolean,
    default: false,
  },
  error: {
    type: String,
    default: "",
  },
});
</script>

<template>
  <header class="app-header">
    <div class="brand">
      <p class="eyebrow">Personal tasks</p>
      <h1>TaskFlow</h1>
      <p class="subtitle">把今天要做的事，安静地放在这里。</p>
    </div>

    <p v-if="!loading && !error" class="summary">
      共 {{ total }} 条
      <span class="summary-dot">·</span>
      未完成 {{ pending }} 条
    </p>
  </header>
</template>

<style scoped>
.app-header {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0;
  text-align: left;
}

.brand {
  min-width: 0;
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

@media (min-width: 961px) {
  .app-header {
    flex-direction: row;
    align-items: flex-end;
    justify-content: space-between;
    gap: 32px;
  }

  .summary {
    flex: 0 0 auto;
    margin: 0 0 4px;
  }
}

@media (max-width: 560px) {
  .subtitle {
    font-size: 14px; /* 小屏副标题略缩，节省纵向空间 */
  }
}
</style>
