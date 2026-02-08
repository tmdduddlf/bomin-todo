import { defineStore } from "pinia";
import { computed, ref } from "vue";
import { API_BASE } from "../api";

export interface AuthUser {
  id: number;
  username: string;
  stars: number;
  level: number;
}

export interface AuthResponse {
  loggedIn: boolean;
  user?: AuthUser | null;
}

const buildApiUrl = (path: string) => {
  if (!API_BASE) return path;
  return `${API_BASE}${path}`;
};

export const useAuthStore = defineStore("auth", () => {
  const user = ref<AuthUser | null>(null);
  const loggedIn = computed(() => Boolean(user.value));
  const loading = ref(false);
  const error = ref("");

  const loadSession = async () => {
    loading.value = true;
    error.value = "";
    try {
      const res = await fetch(buildApiUrl("/api/password-auth/me"), {
        headers: { Accept: "application/json" },
        credentials: "include",
      });
      if (!res.ok) {
        user.value = null;
        return;
      }
      const data = (await res.json()) as AuthResponse;
      user.value = data.loggedIn ? (data.user ?? null) : null;
    } catch (err) {
      user.value = null;
      error.value = err instanceof Error ? err.message : "failed";
    } finally {
      loading.value = false;
    }
  };

  const login = async (username: string, password: string) => {
    loading.value = true;
    error.value = "";
    try {
      const res = await fetch(buildApiUrl("/api/password-auth/login"), {
        method: "POST",
        headers: { "Content-Type": "application/json", Accept: "application/json" },
        credentials: "include",
        body: JSON.stringify({ username, password }),
      });
      if (!res.ok) {
        throw new Error("invalid_credentials");
      }
      const data = (await res.json()) as AuthResponse;
      user.value = data.loggedIn ? (data.user ?? null) : null;
      return data.loggedIn;
    } catch (err) {
      error.value = err instanceof Error ? err.message : "failed";
      user.value = null;
      return false;
    } finally {
      loading.value = false;
    }
  };

  const logout = async () => {
    await fetch(buildApiUrl("/api/password-auth/logout"), {
      method: "POST",
      headers: { Accept: "application/json" },
      credentials: "include",
    });
    user.value = null;
  };

  return { user, loggedIn, loading, error, loadSession, login, logout };
});
