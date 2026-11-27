<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from "vue";
import { updateNote } from "../api/taskApi";
import { formatDateTime } from "../utils/format";

const props = defineProps({
  task: {
    type: Object,
    default: null,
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

const emit = defineEmits(["close", "updated"]);

const noteDraft = ref("");
const savingNote = ref(false);
const noteError = ref("");
const noteSaved = ref(false);

watch(
  () => props.task,
  (task) => {
    noteDraft.value = task?.note ?? "";
  },
  { immediate: true }
);

async function saveNote() {
  if (!props.task || savingNote.value) return;

  savingNote.value = true;
  noteError.value = "";
  noteSaved.value = false;

  try {
    const response = await updateNote(props.task.id, noteDraft.value);
    noteDraft.value = response.data.note ?? "";
    noteSaved.value = true;
    emit("updated", response.data);
  } catch (e) {
    noteError.value =
      e.response?.data?.message || "保存备注失败，请稍后重试";
    console.error(e);
  } finally {
    savingNote.value = false;
  }
}

function handleKeydown(event) {
  if (event.key === "Escape") {
    emit("close");
  }
}

onMounted(() => {
  document.addEventListener("keydown", handleKeydown);
  document.body.style.overflow = "hidden";
});

onBeforeUnmount(() => {
  document.removeEventListener("keydown", handleKeydown);
  document.body.style.overflow = "";
});
</script>

<template>
  <div class="overlay" @click.self="emit('close')">
    <section
      class="dialog"
      role="dialog"
      aria-modal="true"
      aria-labelledby="detail-title"
    >
      <header class="dialog-header">
        <div>
          <p class="eyebrow">Task detail</p>
          <h2 id="detail-title">任务详情</h2>
        </div>
        <button
          type="button"
          class="close-btn"
          aria-label="关闭任务详情"
          @click="emit('close')"
        >
          ×
        </button>
      </header>

      <p v-if="loading" class="state">正在加载任务详情…</p>

      <p v-else-if="error" class="error" role="alert">{{ error }}</p>

      <template v-else-if="task">
        <p class="detail-title">{{ task.title }}</p>

        <dl class="detail-list">
          <div>
            <dt>状态</dt>
            <dd>
              <span
                class="status"
                :class="task.completed ? 'status-done' : 'status-pending'"
              >
                {{ task.completed ? "已完成" : "未完成" }}
              </span>
            </dd>
          </div>
          <div>
            <dt>创建时间</dt>
            <dd>{{ formatDateTime(task.createdAt) }}</dd>
          </div>
          <div>
            <dt>修改时间</dt>
            <dd>{{ formatDateTime(task.updatedAt) }}</dd>
          </div>
          <div>
            <dt>任务 ID</dt>
            <dd>#{{ task.id }}</dd>
          </div>
        </dl>

        <section class="note-section">
          <label for="task-note">备注</label>
          <textarea
            id="task-note"
            v-model="noteDraft"
            rows="4"
            maxlength="1000"
            placeholder="选填：补充任务背景、验收标准或注意事项…"
            :disabled="savingNote"
            @input="noteSaved = false"
          ></textarea>
          <div class="note-actions">
            <span class="note-count">{{ noteDraft.length }}/1000</span>
            <button type="button" :disabled="savingNote" @click="saveNote">
              {{ savingNote ? "保存中…" : "保存备注" }}
            </button>
          </div>
          <p v-if="noteError" class="error note-message" role="alert">
            {{ noteError }}
          </p>
          <p v-else-if="noteSaved" class="success note-message">
            备注已保存
          </p>
        </section>
      </template>
    </section>
  </div>
</template>

<style scoped>
.overlay {
  position: fixed;
  inset: 0;
  z-index: 50;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: rgba(45, 38, 33, 0.38);
  backdrop-filter: blur(5px);
}

.dialog {
  width: min(520px, 100%);
  max-height: 88vh;
  overflow-y: auto;
  padding: 28px;
  background: #fffdf9;
  border: 1px solid var(--line);
  border-radius: 24px;
  box-shadow: var(--shadow);
}

.dialog-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.eyebrow {
  margin: 0 0 8px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: var(--apricot-deep);
}

h2 {
  margin: 0;
  font-family: var(--font-display);
  font-size: 26px;
  font-weight: 500;
  color: var(--ink);
}

.close-btn {
  flex: 0 0 auto;
  width: 32px;
  height: 32px;
  padding: 0;
  font-size: 22px;
  line-height: 1;
  color: var(--ink-soft);
  background: var(--surface-soft);
  border: 1px solid var(--line);
  border-radius: 50%;
  cursor: pointer;
}

.close-btn:hover {
  color: var(--ink);
  border-color: var(--line-strong);
}

.detail-title {
  margin: 24px 0 20px;
  font-size: 18px;
  line-height: 1.6;
  color: var(--ink);
  word-break: break-word;
}

.detail-list {
  display: grid;
  gap: 12px;
  margin: 0;
}

.detail-list > div {
  display: grid;
  grid-template-columns: 80px 1fr;
  gap: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--line);
}

.detail-list > div:last-child {
  padding-bottom: 0;
  border-bottom: none;
}

dt {
  font-size: 12px;
  color: var(--ink-soft);
}

dd {
  margin: 0;
  font-size: 13px;
  line-height: 1.5;
  color: var(--ink);
}

.status {
  display: inline-block;
  padding: 4px 9px;
  font-size: 11px;
  font-weight: 600;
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

.state,
.error {
  margin: 24px 0 0;
  font-size: 13px;
  line-height: 1.6;
}

.state {
  color: var(--ink-soft);
}

.error {
  padding: 11px 14px;
  color: var(--danger);
  background: var(--danger-wash);
  border: 1px solid #ebcfc6;
  border-radius: 12px;
}

.note-section {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid var(--line);
}

.note-section label {
  display: block;
  margin-bottom: 8px;
  font-size: 12px;
  color: var(--ink-soft);
}

.note-section textarea {
  box-sizing: border-box;
  width: 100%;
  min-height: 96px;
  padding: 12px 14px;
  font: inherit;
  font-size: 13px;
  line-height: 1.6;
  color: var(--ink);
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 12px;
  outline: none;
  resize: vertical;
}

.note-section textarea:focus {
  border-color: var(--apricot);
  box-shadow: 0 0 0 3px rgba(217, 154, 120, 0.16);
}

.note-section textarea:disabled {
  opacity: 0.65;
  cursor: wait;
}

.note-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 10px;
}

.note-count {
  font-size: 11px;
  color: var(--ink-soft);
}

.note-actions button {
  padding: 8px 14px;
  font-size: 12px;
  font-weight: 600;
  color: #fff9f4;
  background: var(--apricot-deep);
  border: none;
  border-radius: 9px;
  cursor: pointer;
}

.note-actions button:hover:not(:disabled) {
  background: #8f4f35;
}

.note-actions button:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.success {
  color: #5f7058;
}

.note-message {
  margin: 10px 0 0;
  font-size: 12px;
}

@media (max-width: 560px) {
  .dialog {
    padding: 22px;
    border-radius: 20px;
  }

  .detail-list > div {
    grid-template-columns: 70px 1fr;
  }
}
</style>
