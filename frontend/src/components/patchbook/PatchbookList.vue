<template>
  <section class="panel patchbook">
    <div class="patchbook-header">
      <div>
        <h2>Patchbook</h2>
        <p class="panel-sub">요구사항별 패치 묶음을 확인하세요.</p>
        <div class="patchbook-admin-nav">
          <button class="btn ghost small is-active" @click="goPatchbook">Patchbook</button>
          <button class="btn ghost small" @click="goSentenceManager">문장 실천 관리</button>
        </div>
      </div>
      <input
        class="patchbook-search"
        type="search"
        placeholder="제목/태그/요구사항 검색"
        :value="query"
        @input="onQuery"
      />
    </div>

    <div v-if="state.loading" class="muted">불러오는 중...</div>
    <div v-else-if="state.error" class="alert error">
      <strong>불러오기 실패</strong>
      <div>{{ state.error }}</div>
      <button class="btn primary" @click="load">재시도</button>
      <details class="debug-panel" open>
        <summary>Debug info</summary>
        <pre>{{ debugPayload }}</pre>
      </details>
    </div>
    <div v-else-if="filtered.length === 0" class="empty">표시할 항목이 없습니다.</div>
    <div v-else class="patchbook-list">
      <article
        v-for="item in filtered"
        :key="item.slug"
        class="patchbook-card"
        @click="goDetail(item.slug)"
      >
        <div class="patchbook-title">{{ item.displayTitle }}</div>
        <div class="patchbook-meta">
          <span>{{ item.date }}</span>
          <span v-if="item.tags.length">{{ item.tags.join(", ") }}</span>
        </div>
      </article>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { fetchPatchList, getPatchbookDebug, type PatchListItem } from "../../patchbook/api";
import { setPath } from "../../router";

// [PATCH:insurance-premium-period-sheet] patchbook list view for closed-network handoff

const state = reactive({
  loading: false,
  error: "",
  items: [] as PatchListItem[],
});

const query = ref("");
const lastFailedAt = ref("");

const load = async () => {
  state.loading = true;
  state.error = "";
  try {
    // [PATCH:insurance-premium-period-sheet] load patchbook list
    state.items = await fetchPatchList();
  } catch (error) {
    state.error = error instanceof Error ? error.message : String(error);
    lastFailedAt.value = new Date().toISOString();
  } finally {
    state.loading = false;
  }
};

const filtered = computed(() => {
  const q = query.value.trim().toLowerCase();
  if (!q) return state.items;
  return state.items.filter((item) => {
    return (
      item.displayTitle.toLowerCase().includes(q) ||
      item.title.toLowerCase().includes(q) ||
      item.request.toLowerCase().includes(q) ||
      item.tags.join(" ").toLowerCase().includes(q)
    );
  });
});

const onQuery = (event: Event) => {
  query.value = (event.target as HTMLInputElement).value;
};

const goDetail = (slug: string) => {
  setPath(`/patchbook/${slug}`);
};

const goPatchbook = () => {
  setPath("/patchbook");
};

const goSentenceManager = () => {
  setPath("/admin/sentences");
};

const debugPayload = computed(() => {
  const payload = {
    at: lastFailedAt.value,
    path: window.location.pathname,
    href: window.location.href,
    origin: window.location.origin,
    userAgent: navigator.userAgent,
    online: navigator.onLine,
    transport: getPatchbookDebug(),
  };
  return JSON.stringify(payload, null, 2);
});

onMounted(() => {
  void load();
});
</script>
