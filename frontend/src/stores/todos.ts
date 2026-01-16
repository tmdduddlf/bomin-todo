import { defineStore } from "pinia";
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
    context: JSON.stringify({ action })
  };
  addLocalClientError(payload);
  try {
    await fetch(`${API_BASE}/api/client-errors`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });
  } catch {
    // Ignore logging failures to avoid cascading errors.
  }
};

export const useTodoStore = defineStore("todos", {
  state: () => ({
    items: [] as Todo[],
    loading: false,
    error: null as string | null
  }),
  actions: {
    async fetchByDate(date: string) {
      this.loading = true;
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/api/todos?date=${date}`);
        if (!res.ok) {
          this.error = "투두를 불러오지 못했습니다.";
          return;
        }
        this.items = await res.json();
      } catch (error) {
        console.error("fetchByDate failed", error);
        void logClientError("fetchByDate", error);
        this.error = "네트워크 오류가 발생했습니다.";
      } finally {
        this.loading = false;
      }
    },
    async addTodo(date: string, title: string, priority: Todo["priority"]) {
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/api/todos`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ date, title, priority })
        });
        if (!res.ok) {
          this.error = "투두를 추가하지 못했습니다.";
          return;
        }
        const created = await res.json();
        this.items = [...this.items, created];
      } catch (error) {
        console.error("addTodo failed", error);
        void logClientError("addTodo", error);
        this.error = "네트워크 오류가 발생했습니다.";
      }
    },
    async updateTodo(
      todo: Todo,
      changes: { title?: string; completed?: boolean; priority?: Todo["priority"] }
    ) {
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/api/todos/${todo.id}`, {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            title: changes.title ?? todo.title,
            completed: changes.completed ?? todo.completed,
            priority: changes.priority ?? todo.priority
          })
        });
        if (!res.ok) {
          this.error = "투두를 수정하지 못했습니다.";
          return;
        }
        const updated = await res.json();
        this.items = this.items.map((item) => (item.id === updated.id ? updated : item));
      } catch (error) {
        console.error("updateTodo failed", error);
        void logClientError("updateTodo", error);
        this.error = "네트워크 오류가 발생했습니다.";
      }
    },
    async deleteTodo(id: number) {
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/api/todos/${id}`, { method: "DELETE" });
        if (!res.ok) {
          this.error = "투두를 삭제하지 못했습니다.";
          return;
        }
        this.items = this.items.filter((item) => item.id !== id);
      } catch (error) {
        console.error("deleteTodo failed", error);
        void logClientError("deleteTodo", error);
        this.error = "네트워크 오류가 발생했습니다.";
      }
    },
    async persistOrder(date: string, orderedIds: number[]) {
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/api/todos/order`, {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ date, orderedIds })
        });
        if (!res.ok) {
          this.error = "정렬 순서를 저장하지 못했습니다.";
        }
      } catch (error) {
        console.error("persistOrder failed", error);
        void logClientError("persistOrder", error);
        this.error = "네트워크 오류가 발생했습니다.";
      }
    }
  }
});
