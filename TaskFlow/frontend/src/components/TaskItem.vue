<script setup>
import { ref, watch } from "vue";

const props = defineProps({
  task: {
    type: Object,
    required: true,
  },
  editing: {
    type: Boolean,
    default: false,
  },
  saving: {
    type: Boolean,
    default: false,
  },
  updating: {
    type: Boolean,
    default: false,
  },
  deleting: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["toggle", "edit", "cancel", "save", "delete", "detail"]);

const draft = ref("");

watch(
  () => props.editing,
  (editing) => {
    if (editing) {
      draft.value = props.task.title;
    }
  },
  { immediate: true }
);

function handleToggle(event) {
  emit("toggle", props.task, event);
}

function handleEdit() {
  emit("edit", props.task);
}

function handleSave() {
  emit("save", props.task, draft.value);
}
</script>

<template>
  <li class="task-item" :class="{ 'is-done': task.completed }">
    <template v-if="!editing">
      <div class="task-main">
        <label class="task-check">
          <input
            type="checkbox"
            :checked="task.completed"
            :disabled="updating || deleting"
            :aria-label="task.completed ? '标记为未完成' : '标记为已完成'"
            @change="handleToggle"
          />
        </label>
        <button
          type="button"
          class="task-title"
          @click="emit('detail', task)"
        >
          {{ task.title }}
        </button>
      </div>

      <div class="task-actions">
        <span
          class="status"
          :class="task.completed ? 'status-done' : 'status-pending'"
        >
          {{ task.completed ? "已完成" : "未完成" }}
        </span>

        <button
          type="button"
          class="edit-btn"
          :disabled="deleting"
          @click="handleEdit"
        >
          编辑
        </button>

        <button
          type="button"
          class="delete-btn"
          :disabled="deleting"
          @click="emit('delete', task)"
        >
          {{ deleting ? "删除中…" : "删除" }}
        </button>
      </div>
    </template>

    <div v-else class="task-edit">
      <input
        v-model="draft"
        type="text"
        maxlength="200"
        aria-label="修改任务标题"
        :disabled="saving"
        @keyup.enter="handleSave"
        @keyup.esc="emit('cancel')"
      />
      <button
        type="button"
        class="save-btn"
        :disabled="saving"
        @click="handleSave"
      >
        {{ saving ? "保存中…" : "保存" }}
      </button>
      <button type="button" class="cancel-btn" @click="emit('cancel')">
        取消
      </button>
    </div>
  </li>
</template>

<style scoped>
.task-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 16px;
  background: var(--surface-soft);
  border: 1px solid var(--line);
  border-radius: 15px;
  transition:
    border-color 0.2s ease,
    transform 0.2s ease,
    background 0.2s ease;
}

.task-item:hover {
  border-color: var(--line-strong);
  transform: translateY(-1px);
}

.task-main {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.task-check {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.task-main input {
  appearance: none;
  -webkit-appearance: none;
  flex: 0 0 auto;
  width: 20px;
  height: 20px;
  margin: 0;
  position: relative;
  cursor: pointer;
  background: var(--surface);
  border: 1.5px solid var(--line-strong);
  border-radius: 50%;
  transition:
    background 0.2s ease,
    border-color 0.2s ease,
    box-shadow 0.2s ease;
}

.task-main input:hover {
  border-color: var(--apricot);
}

.task-main input:checked {
  background-color: var(--apricot);
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 16 16'%3E%3Cpath d='M3.5 8.5l3 3 6-7' fill='none' stroke='white' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'/%3E%3C/svg%3E");
  background-size: 12px 12px;
  background-position: center;
  background-repeat: no-repeat;
  border-color: var(--apricot);
}

.task-main input:focus-visible {
  outline: none;
  box-shadow: 0 0 0 4px rgba(217, 154, 120, 0.24);
}

.task-main input:disabled {
  opacity: 0.5;
  cursor: wait;
}

.task-title {
  min-width: 0;
  padding: 0;
  font: inherit;
  font-size: 15px;
  line-height: 1.6;
  color: var(--ink);
  text-align: left;
  background: transparent;
  border: none;
  cursor: pointer;
  word-break: break-word;
}

.task-title:hover {
  color: var(--apricot-deep);
}

.task-title:focus-visible {
  outline: none;
  text-decoration: underline;
  text-underline-offset: 3px;
}

.is-done .task-title {
  color: var(--ink-soft);
  text-decoration: line-through;
  text-decoration-color: rgba(140, 126, 115, 0.55);
}

.task-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 0 0 auto;
}

.status {
  flex: 0 0 auto;
  padding: 5px 10px;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.04em;
  border-radius: 999px;
}

.status-pending {
  color: #8a5a3f;
  background: var(--apricot-wash);
}

.status-done {
  color: #5f7058;
  background: var(--sage-wash);
}

.edit-btn {
  padding: 4px 8px;
  font-size: 12px;
  color: var(--apricot-deep);
  background: transparent;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.edit-btn:hover {
  background: var(--apricot-wash);
}

.edit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.delete-btn {
  padding: 4px 8px;
  font-size: 12px;
  color: var(--danger);
  background: transparent;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.delete-btn:hover:not(:disabled) {
  background: var(--danger-wash);
}

.delete-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.task-edit {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.task-edit input {
  flex: 1;
  min-width: 0;
  padding: 8px 10px;
  font-size: 14px;
  color: var(--ink);
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 8px;
  outline: none;
}

.task-edit input:focus {
  border-color: var(--apricot);
  box-shadow: 0 0 0 3px rgba(217, 154, 120, 0.16);
}

.save-btn,
.cancel-btn {
  flex: 0 0 auto;
  padding: 8px 12px;
  font-size: 12px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
}

.save-btn {
  color: #fff9f4;
  background: var(--apricot-deep);
}

.save-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.cancel-btn {
  color: var(--ink-soft);
  background: var(--surface);
  border: 1px solid var(--line);
}

@media (max-width: 560px) {
  .task-item {
    align-items: flex-start;
  }

  .task-edit {
    flex-wrap: wrap;
  }

  /* 手机端把空间让给任务标题，状态仍可通过勾选框判断 */
  .status {
    display: none;
  }
}
</style>
