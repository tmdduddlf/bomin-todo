<template>
  <section class="page admin-users-page">
    <header class="topbar">
      <h1>회원 관리</h1>
      <button class="button-ghost" type="button" @click="goHome">홈</button>
    </header>

    <div class="card neo-card form-card">
      <h2>회원 등록</h2>
      <form class="user-form" @submit.prevent="submitUser">
        <label class="field">
          <span>아이디</span>
          <input v-model.trim="createForm.username" type="text" placeholder="아이디 입력" />
        </label>
        <label class="field">
          <span>비밀번호</span>
          <input v-model.trim="createForm.password" type="password" placeholder="비밀번호 입력" />
        </label>
        <button class="button-primary" type="submit">등록</button>
      </form>
      <div v-if="formError" class="alert error">
        <strong>등록 실패</strong>
        <div>{{ formError }}</div>
      </div>
    </div>

    <div class="card neo-card list-card">
      <div class="list-header">
        <h2>회원 목록</h2>
        <span class="small-text">{{ users.length }}명</span>
      </div>

      <div v-if="loading" class="muted">불러오는 중...</div>
      <div v-else-if="error" class="alert error">
        <strong>불러오기 실패</strong>
        <div>{{ error }}</div>
      </div>

      <div v-else class="user-list">
        <article v-for="user in users" :key="user.id" class="user-card">
          <div class="user-meta">
            <strong>{{ user.username }}</strong>
            <span class="small-text">id {{ user.id }}</span>
          </div>
          <div class="small-text">created {{ formatDate(user.createdAt) }}</div>
          <div class="small-text">updated {{ formatDate(user.updatedAt) }}</div>

          <div class="user-actions">
            <button class="button-ghost" type="button" @click="startEdit(user)">수정</button>
            <button class="button-ghost danger" type="button" @click="deleteUser(user)">삭제</button>
          </div>

          <form v-if="editingId === user.id" class="edit-form" @submit.prevent="saveEdit(user)">
            <label class="field">
              <span>아이디</span>
              <input v-model.trim="editForm.username" type="text" />
            </label>
            <label class="field">
              <span>비밀번호(변경 시)</span>
              <input v-model.trim="editForm.password" type="password" placeholder="변경 시에만 입력" />
            </label>
            <div class="edit-actions">
              <button class="button-primary" type="submit">저장</button>
              <button class="button-ghost" type="button" @click="cancelEdit">취소</button>
            </div>
            <div v-if="editError" class="alert error">
              <strong>수정 실패</strong>
              <div>{{ editError }}</div>
            </div>
          </form>
        </article>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { API_BASE } from "../api";
import { useAuthStore } from "../stores/auth";

type AdminUser = {
  id: number;
  username: string;
  createdAt: string;
  updatedAt: string;
};

const router = useRouter();
const auth = useAuthStore();

const users = ref<AdminUser[]>([]);
const loading = ref(false);
const error = ref("");
const formError = ref("");
const editError = ref("");
const editingId = ref<number | null>(null);

const createForm = reactive({
  username: "",
  password: "",
});

const editForm = reactive({
  username: "",
  password: "",
});

const buildApiUrl = (path: string) => {
  if (!API_BASE) return path;
  return `${API_BASE}${path}`;
};

const formatDate = (value: string) => {
  if (!value) return "-";
  const dt = new Date(value);
  return dt.toLocaleString("ko-KR", { hour12: false });
};

const loadUsers = async () => {
  loading.value = true;
  error.value = "";
  try {
    const res = await fetch(buildApiUrl("/api/admin/users"), {
      headers: { Accept: "application/json" },
      credentials: "include",
    });
    if (res.status === 401) {
      router.replace("/login");
      return;
    }
    if (!res.ok) {
      throw new Error("failed_to_load");
    }
    users.value = (await res.json()) as AdminUser[];
  } catch (err) {
    error.value = err instanceof Error ? err.message : "failed";
  } finally {
    loading.value = false;
  }
};

onMounted(async () => {
  await auth.loadSession();
  if (!auth.loggedIn || auth.user?.username !== "admin") {
    router.replace("/login");
    return;
  }
  await loadUsers();
});

const submitUser = async () => {
  formError.value = "";
  if (!createForm.username || !createForm.password) {
    formError.value = "아이디와 비밀번호를 입력하세요.";
    return;
  }
  try {
    const res = await fetch(buildApiUrl("/api/admin/users"), {
      method: "POST",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      credentials: "include",
      body: JSON.stringify(createForm),
    });
    if (!res.ok) {
      throw new Error("failed_to_create");
    }
    createForm.username = "";
    createForm.password = "";
    await loadUsers();
  } catch (err) {
    formError.value = err instanceof Error ? err.message : "failed";
  }
};

const startEdit = (user: AdminUser) => {
  editError.value = "";
  editingId.value = user.id;
  editForm.username = user.username;
  editForm.password = "";
};

const cancelEdit = () => {
  editingId.value = null;
  editForm.username = "";
  editForm.password = "";
  editError.value = "";
};

const saveEdit = async (user: AdminUser) => {
  editError.value = "";
  const payload: Record<string, string> = {};
  if (editForm.username && editForm.username !== user.username) {
    payload.username = editForm.username;
  }
  if (editForm.password) {
    payload.password = editForm.password;
  }
  if (Object.keys(payload).length === 0) {
    cancelEdit();
    return;
  }
  try {
    const res = await fetch(buildApiUrl(`/api/admin/users/${user.id}`), {
      method: "PUT",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      credentials: "include",
      body: JSON.stringify(payload),
    });
    if (!res.ok) {
      throw new Error("failed_to_update");
    }
    await loadUsers();
    cancelEdit();
  } catch (err) {
    editError.value = err instanceof Error ? err.message : "failed";
  }
};

const deleteUser = async (user: AdminUser) => {
  if (!confirm(`삭제할까요? (${user.username})`)) return;
  const res = await fetch(buildApiUrl(`/api/admin/users/${user.id}`), {
    method: "DELETE",
    headers: { Accept: "application/json" },
    credentials: "include",
  });
  if (res.ok) {
    await loadUsers();
  }
};

const goHome = () => {
  router.push("/");
};
</script>

<style scoped>
.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.form-card,
.list-card {
  margin-top: 12px;
}

.user-form,
.edit-form {
  display: grid;
  gap: 10px;
  margin-top: 12px;
}

.field {
  display: grid;
  gap: 6px;
  font-weight: 700;
}

.field input {
  border: 2px solid rgba(16, 34, 22, 0.15);
  border-radius: 14px;
  padding: 10px 12px;
  font-size: 14px;
}

.list-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.user-list {
  display: grid;
  gap: 12px;
  margin-top: 12px;
}

.user-card {
  border: 2px solid rgba(16, 34, 22, 0.12);
  border-radius: 16px;
  padding: 12px;
  background: var(--color-surface);
  display: grid;
  gap: 6px;
}

.user-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-actions {
  display: flex;
  gap: 8px;
  margin-top: 4px;
}

.edit-actions {
  display: flex;
  gap: 8px;
}

.button-primary {
  width: auto;
  padding: 10px 14px;
  font-size: 14px;
  box-shadow: none;
}

.danger {
  color: #a11;
}
</style>
