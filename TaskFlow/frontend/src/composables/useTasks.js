import { computed, ref } from "vue";
import {
  createTask as apiCreateTask,
  deleteTask as apiDeleteTask,
  getTasks,
  updateStatus,
  updateTitle,
} from "../api/taskApi";

/**
 * 任务列表的全部数据与操作。
 *
 * 组件只负责渲染和转发用户操作，这里负责：
 * - 列表数据、筛选条件、加载/错误状态
 * - 参数校验（与后端规则保持一致，仅做即时提示，最终以后端为准）
 * - 调用接口，并用返回值更新本地列表（服务端为准）
 */
export function useTasks() {
  const tasks = ref([]);
  const status = ref("all");
  const loading = ref(false);
  const creating = ref(false);
  const error = ref("");

  // 行内操作的状态：同一时间只允许一个任务处于某种操作中
  const editingId = ref(null);
  const savingId = ref(null);
  const updatingId = ref(null);
  const deletingId = ref(null);

  const filterOptions = [
    { value: "all", label: "全部" },
    { value: "active", label: "未完成" },
    { value: "completed", label: "已完成" },
  ];

  const pendingCount = computed(
    () => tasks.value.filter((task) => !task.completed).length
  );

  /**
   * 标题校验的唯一实现。前端只用于即时提示，
   * 后端 TaskService 会按同样规则再校验一次。
   */
  function validateTitle(rawTitle) {
    const title = (rawTitle ?? "").trim();

    if (!title) {
      return { ok: false, title, message: "任务标题不能为空" };
    }
    if (title.length > 200) {
      return { ok: false, title, message: "任务标题长度不能超过 200 个字符" };
    }
    return { ok: true, title, message: "" };
  }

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
    return loadTasks();
  }

  /** @returns {Promise<boolean>} 是否创建成功 */
  async function create(rawTitle) {
    const { ok, title, message } = validateTitle(rawTitle);

    if (!ok) {
      error.value = message;
      return false;
    }

    creating.value = true;
    error.value = "";

    try {
      const response = await apiCreateTask(title);
      // 当前筛选是「已完成」时，新任务不该出现在列表里
      if (status.value !== "completed") {
        tasks.value.push(response.data);
      }
      return true;
    } catch (e) {
      error.value = e.response?.data?.message || "创建任务失败，请稍后重试";
      console.error(e);
      return false;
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

  async function saveTitle(task, rawTitle) {
    const { ok, title, message } = validateTitle(rawTitle);

    if (!ok) {
      error.value = message;
      return;
    }

    savingId.value = task.id;
    error.value = "";

    try {
      const response = await updateTitle(task.id, title);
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

  async function toggle(task, event) {
    if (updatingId.value !== null) return;

    updatingId.value = task.id;
    error.value = "";

    try {
      const response = await updateStatus(task.id, !task.completed);
      const updated = response.data;

      // 状态变化后可能不再符合当前筛选，需要从列表里移除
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

  async function remove(task) {
    if (deletingId.value !== null) return;

    const confirmed = window.confirm(`确定删除「${task.title}」吗？`);
    if (!confirmed) return;

    deletingId.value = task.id;
    error.value = "";

    try {
      await apiDeleteTask(task.id);
      tasks.value = tasks.value.filter((t) => t.id !== task.id);
    } catch (e) {
      error.value = e.response?.data?.message || "删除任务失败，请稍后重试";
      console.error(e);
    } finally {
      deletingId.value = null;
    }
  }

  return {
    // 状态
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
    // 操作
    loadTasks,
    changeFilter,
    create,
    startEdit,
    cancelEdit,
    saveTitle,
    toggle,
    remove,
  };
}
