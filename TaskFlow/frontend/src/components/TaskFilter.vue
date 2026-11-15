<script setup>
defineProps({
  status: {
    type: String,
    default: "all",
  },
  options: {
    type: Array,
    required: true,
  },
});

defineEmits(["change"]);
</script>

<template>
  <div class="filters" role="group" aria-label="任务筛选">
    <button
      v-for="filter in options"
      :key="filter.value"
      type="button"
      class="filter-btn"
      :class="{ active: status === filter.value }"
      :aria-pressed="status === filter.value"
      @click="$emit('change', filter.value)"
    >
      {{ filter.label }}
    </button>
  </div>
</template>

<style scoped>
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

@media (max-width: 560px) {
  .filters {
    display: flex; /* 从 inline-flex 改为 flex，可占满整行 */
    width: 100%; /* 筛选组撑满屏幕宽度 */
  }

  .filter-btn {
    flex: 1; /* 三个按钮等分宽度，触摸目标更大更好点 */
  }
}
</style>
