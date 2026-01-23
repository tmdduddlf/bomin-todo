## Segment 1 (L1-L65)

```
<template>
  <section class="panel social-login">
    <div class="social-hero">
      <h2>소셜 로그인 데모</h2>
      <p class="panel-sub">카카오/네이버 OAuth + 자동회원가입 + Mock 모드</p>
    </div>

    <div class="social-status">
      <div class="status-card">
        <span class="status-label">상태</span>
        <strong>{{ state.loggedIn ? "로그인됨" : "로그아웃" }}</strong>
        <span class="status-desc">{{ state.statusMessage }}</span>
      </div>
      <div v-if="state.loggedIn && state.user" class="status-card">
        <span class="status-label">프로필</span>
        <strong>{{ state.user.nickname || "이름 없음" }}</strong>
        <span class="status-desc">{{ state.user.provider }} · {{ state.user.email || "이메일 없음" }}</span>
      </div>
    </div>

    <div class="social-actions">
      <button class="btn primary social-btn kakao" @click="startLogin('kakao')">
        카카오로 시작하기
      </button>
      <button class="btn primary social-btn naver" @click="startLogin('naver')">
        네이버로 시작하기
      </button>
      <button v-if="state.loggedIn" class="btn ghost" @click="logout">로그아웃</button>
    </div>

    <div v-if="state.error" class="alert error">
      <strong>로그인 실패</strong>
      <div>{{ state.error }}</div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive } from "vue";
import { API_BASE } from "../../api";

// [PATCH:social-login-oauth] social login demo page
type AuthUser = {
  id: string;
  provider: string;
  providerUserId: string;
  nickname: string;
  email: string;
  updatedAt: string;
};

const state = reactive<{
  loggedIn: boolean;
  user: AuthUser | null;
  statusMessage: string;
  error: string;
}>({
  loggedIn: false,
  user: null,
  statusMessage: "로그인 버튼을 눌러 시작하세요.",
  error: "",
});

const buildApiUrl = (path: string) => {
  if (!API_BASE) return path;
```

설명: OAuth state를 검증해 CSRF를 방지하는 구간입니다.

## Segment 2 (L68-L122)

```

const loadMe = async () => {
  try {
    const res = await fetch(buildApiUrl("/api/auth/me"), {
      headers: { Accept: "application/json" },
      credentials: "include",
    });
    if (!res.ok) {
      throw new Error("로그인 상태 조회 실패");
    }
    const data = (await res.json()) as { loggedIn: boolean; user?: AuthUser };
    state.loggedIn = Boolean(data.loggedIn);
    state.user = data.user ?? null;
    state.statusMessage = state.loggedIn
      ? "현재 로그인된 상태입니다."
      : "현재 로그아웃 상태입니다.";
  } catch (error) {
    state.error = error instanceof Error ? error.message : "알 수 없는 오류";
  }
};

const startLogin = (provider: "kakao" | "naver") => {
  const redirect = `${window.location.origin}/demo/social-login`;
  window.location.href = buildApiUrl(
    `/api/auth/${provider}/login?redirect=${encodeURIComponent(redirect)}`
  );
};

const logout = async () => {
  state.error = "";
  try {
    await fetch(buildApiUrl("/api/auth/logout"), {
      method: "POST",
      headers: { Accept: "application/json" },
      credentials: "include",
    });
    state.loggedIn = false;
    state.user = null;
    state.statusMessage = "로그아웃 완료";
  } catch (error) {
    state.error = error instanceof Error ? error.message : "로그아웃 실패";
  }
};

onMounted(() => {
  const params = new URLSearchParams(window.location.search);
  if (params.get("login") === "failed") {
    state.error = params.get("reason") || "로그인 실패";
  } else if (params.get("login") === "success") {
    state.statusMessage = "로그인 성공! 상태 정보를 갱신합니다.";
  }
  void loadMe();
});
</script>

```

설명: OAuth state를 검증해 CSRF를 방지하는 구간입니다.
