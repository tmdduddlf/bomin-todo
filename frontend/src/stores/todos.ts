import { defineStore } from "pinia";
import { ref } from "vue";
import { API_BASE } from "../api";
import { addLocalClientError } from "../logStore";

export interface Todo {
  id: number;
  todoDate: string;
  title: string;
  completed: boolean;
  priority: "HIGH" | "MEDIUM" | "LOW";
  sortOrder: number;
  createdAt: string;
}

const logClientError = async (action: string, error: unknown) => {
  const payload = {
    message: error instanceof Error ? error.message : String(error),
    stack: error instanceof Error ? error.stack ?? null : null,
    url: window.location.href,
    userAgent: navigator.userAgent,
    context: JSON.stringify({ action }),
  };
  addLocalClientError(payload);
  try {
    await fetch(`${API_BASE}/api/client-errors`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
  } catch {
    // Ignore logging failures to avoid cascading errors.
  }
};

export const useTodoStore = defineStore("todos", () => {
  const items = ref<Todo[]>([]);
  const loading = ref(false);
  const error = ref<string | null>(null);

  const fetchByDate = async (date: string) => {
    loading.value = true;
    error.value = null;
    try {
      const res = await fetch(`${API_BASE}/api/todos?date=${date}`);
      if (!res.ok) {
        error.value = "투두를 불러오지 못했습니다.";
        return;
      }
      items.value = await res.json();
    } catch (err) {
      console.error("fetchByDate failed", err);
      void logClientError("fetchByDate", err);
      error.value = "네트워크 오류가 발생했습니다.";
    } finally {
      loading.value = false;
    }
  };

  const addTodo = async (date: string, title: string, priority: Todo["priority"]) => {
    error.value = null;
    try {
      const res = await fetch(`${API_BASE}/api/todos`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ date, title, priority }),
      });
      if (!res.ok) {
        error.value = "투두를 추가하지 못했습니다.";
        return;
      }
      const created = await res.json();
      items.value = [...items.value, created];
    } catch (err) {
      console.error("addTodo failed", err);
      void logClientError("addTodo", err);
      error.value = "네트워크 오류가 발생했습니다.";
    }
  };

  const updateTodo = async (
    todo: Todo,
    changes: { title?: string; completed?: boolean; priority?: Todo["priority"] }
  ) => {
    error.value = null;
    try {
      const res = await fetch(`${API_BASE}/api/todos/${todo.id}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          title: changes.title ?? todo.title,
          completed: changes.completed ?? todo.completed,
          priority: changes.priority ?? todo.priority,
        }),
      });
      if (!res.ok) {
        error.value = "투두를 수정하지 못했습니다.";
        return;
      }
      const updated = await res.json();
      items.value = items.value.map((item) => (item.id === updated.id ? updated : item));
    } catch (err) {
      console.error("updateTodo failed", err);
      void logClientError("updateTodo", err);
      error.value = "네트워크 오류가 발생했습니다.";
    }
  };

  const deleteTodo = async (id: number) => {
    error.value = null;
    try {
      const res = await fetch(`${API_BASE}/api/todos/${id}`, { method: "DELETE" });
      if (!res.ok) {
        error.value = "투두를 삭제하지 못했습니다.";
        return;
      }
      items.value = items.value.filter((item) => item.id !== id);
    } catch (err) {
      console.error("deleteTodo failed", err);
      void logClientError("deleteTodo", err);
      error.value = "네트워크 오류가 발생했습니다.";
    }
  };

  const persistOrder = async (date: string, orderedIds: number[]) => {
    error.value = null;
    try {
      const res = await fetch(`${API_BASE}/api/todos/order`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ date, orderedIds }),
      });
      if (!res.ok) {
        error.value = "정렬 순서를 저장하지 못했습니다.";
      }
    } catch (err) {
      console.error("persistOrder failed", err);
      void logClientError("persistOrder", err);
      error.value = "네트워크 오류가 발생했습니다.";
    }
  };

  return {
    items,
    loading,
    error,
    fetchByDate,
    addTodo,
    updateTodo,
    deleteTodo,
    persistOrder,
  };
});
