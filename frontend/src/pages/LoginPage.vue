<template>
  <section class="page login-page">
    <div class="card neo-card login-card">
      <h1>로그인</h1>
      <p class="small-text">아이디/비밀번호만 입력하면 자동 가입됩니다.</p>

      <form class="login-form" @submit.prevent="submit">
        <label class="field">
          <span>아이디</span>
          <input v-model.trim="form.username" type="text" placeholder="아이디 입력" />
        </label>
        <label class="field">
          <span>비밀번호</span>
          <input v-model.trim="form.password" type="password" placeholder="비밀번호 입력" />
        </label>
        <button class="button-primary" type="submit" :disabled="loading">
          {{ loading ? "로그인 중..." : "로그인 / 가입" }}
        </button>
      </form>

      <div class="sample-links">
        <button class="button-ghost" type="button" @click="goRadioPage">
          라디오 버튼 샘플
        </button>
        <button class="button-ghost" type="button" @click="goCheckboxPage">
          체크박스 샘플
        </button>
      </div>

      <div v-if="error" class="alert error">
        <strong>로그인 실패</strong>
        <div>{{ errorMessage }}</div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "../stores/auth";

const router = useRouter();
const auth = useAuthStore();

const form = reactive({
  username: "승보민",
  password: "1",
});

const loading = computed(() => auth.loading);
const error = computed(() => auth.error);
const errorMessage = computed(() =>
  auth.error === "invalid_credentials" ? "아이디 또는 비밀번호가 올바르지 않습니다." : "다시 시도해 주세요."
);

onMounted(async () => {
  await auth.loadSession();
  if (auth.loggedIn) {
    router.push("/");
  }
});

const submit = async () => {
  if (!form.username || !form.password) return;
  const ok = await auth.login(form.username, form.password);
  if (ok) {
    router.push("/");
  }
};

const goRadioPage = () => {
  router.push("/radio-page");
};

const goCheckboxPage = () => {
  router.push("/checkbox-page");
};
</script>

<style scoped>
.login-page {
  display: grid;
  place-items: center;
  min-height: 100dvh;
}

.login-card {
  width: min(92vw, 420px);
  text-align: left;
}

.login-form {
  margin-top: 20px;
  display: grid;
  gap: 12px;
}

.sample-links {
  margin-top: 14px;
  display: grid;
  gap: 8px;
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
</style>
