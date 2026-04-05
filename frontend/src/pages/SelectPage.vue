<template>
  <section class="page sel-page">
    <header class="sel-hero">
      <div class="sel-hero-copy">
        <div class="eyebrow">SELECT LAB</div>
        <h1>셀렉트 박스 패턴 샘플</h1>
        <p>
          화면 상태는 모두 서비스 TS에서 관리하고, 뷰는 데이터를 받아 그리는 데 집중합니다.
          변경 허용, 변경 복원, 복원 후 API 호출 3가지 케이스를 한 화면에 모았습니다.
        </p>
      </div>

      <div class="sel-hero-side">
        <div class="hero-chip">src {{ svc.ui.value.src }}</div>
        <div class="hero-chip" :class="{ 'is-live': svc.ui.value.loading }">
          {{ svc.ui.value.loading ? "API 진행중" : "API 대기중" }}
        </div>
        <button class="button-ghost" type="button" @click="goDash">대시보드</button>
      </div>
    </header>

    <section class="sel-layout">
      <section class="sel-panel">
        <div class="panel-head">
          <div>
            <div class="panel-kicker">Pattern</div>
            <h2>셀렉트 박스 목록</h2>
          </div>
          <span class="panel-badge">{{ svc.boxList.value.length }} items</span>
        </div>

        <div class="sel-body">
          <AppSelectBox
            v-for="box in svc.boxList.value"
            :key="box.id"
            :box="box"
            @chg="onChg"
          />
        </div>
      </section>

      <aside class="sel-side">
        <section class="sel-note">
          <div class="panel-kicker">Flow</div>
          <h3>현재 상태</h3>
          <p>{{ svc.ui.value.msg }}</p>
        </section>

        <section class="sel-guide">
          <div class="panel-kicker">Mode</div>
          <h3>동작 규칙</h3>

          <article
            v-for="guide in svc.guideList.value"
            :key="guide.mode"
            class="guide-card"
          >
            <strong>{{ guide.title }}</strong>
            <span>{{ guide.text }}</span>
          </article>
        </section>
      </aside>
    </section>
  </section>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import AppSelectBox from "../components/common/AppSelectBox.vue";
import { selectPageSvc } from "../services/selectPageService";

const route = useRoute();
const router = useRouter();
const svc = selectPageSvc.getData();

onMounted(function () {
  svc.tools.boot(route.query);
});

function onChg(id: string, val: string) {
  void svc.tools.chg(id, val);
}

function goDash() {
  router.push("/");
}
</script>

<style scoped>
.sel-page {
  display: grid;
  gap: 20px;
  padding-bottom: 80px;
  width: 100%;
}

.sel-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(260px, 0.6fr);
  gap: 18px;
  padding: 28px;
  border: 3px solid #102216;
  border-radius: 32px;
  background:
    radial-gradient(circle at top left, rgba(255, 214, 125, 0.82), transparent 28%),
    linear-gradient(135deg, #fff7df 0%, #ffffff 52%, #e8f3e3 100%);
  box-shadow: 10px 10px 0 rgba(16, 34, 22, 0.18);
}

.sel-hero-copy {
  display: grid;
  gap: 8px;
}

.sel-hero-copy h1 {
  margin: 2px 0 4px;
  font-size: clamp(34px, 5vw, 54px);
  line-height: 0.98;
  letter-spacing: -0.03em;
}

.sel-hero-copy p {
  margin: 0;
  max-width: 620px;
  color: #415246;
  line-height: 1.6;
}

.eyebrow {
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 0.14em;
}

.sel-hero-side {
  display: grid;
  gap: 12px;
  align-content: start;
  justify-items: stretch;
  max-width: 320px;
  margin-left: auto;
}

.hero-chip {
  padding: 12px 14px;
  border: 3px solid #102216;
  border-radius: 18px;
  background: #fffef7;
  font-size: 13px;
  font-weight: 900;
}

.hero-chip.is-live {
  background: #102216;
  color: #fffef7;
}

.sel-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(300px, 0.75fr);
  gap: 20px;
}

.sel-panel,
.sel-note,
.sel-guide {
  padding: 20px;
  border: 3px solid #102216;
  border-radius: 28px;
  background: #fff;
  box-shadow: 8px 8px 0 rgba(16, 34, 22, 0.14);
}

.sel-side {
  display: grid;
  gap: 18px;
  align-content: start;
}

.panel-head {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  align-items: flex-start;
  margin-bottom: 18px;
}

.panel-head h2,
.sel-note h3,
.sel-guide h3 {
  margin: 4px 0 0;
}

.panel-kicker {
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: #526359;
}

.panel-badge {
  padding: 8px 10px;
  border: 3px solid #102216;
  border-radius: 999px;
  background: #102216;
  color: #fffef7;
  font-size: 12px;
  font-weight: 900;
}

.sel-body {
  display: grid;
  gap: 18px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.sel-note {
  display: grid;
  gap: 8px;
}

.sel-note p {
  margin: 0;
  color: #3d4f44;
  line-height: 1.55;
}

.sel-guide {
  display: grid;
  gap: 12px;
}

.guide-card {
  display: grid;
  gap: 6px;
  padding: 14px;
  border: 3px solid #102216;
  border-radius: 20px;
  background: #fff9ea;
}

.guide-card strong {
  font-size: 13px;
}

.guide-card span {
  color: #45564a;
  font-size: 13px;
  line-height: 1.45;
}

@media (max-width: 1040px) {
  .sel-layout {
    grid-template-columns: minmax(0, 1fr);
  }

  .sel-side {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 860px) {
  .sel-hero,
  .sel-body,
  .sel-side {
    grid-template-columns: minmax(0, 1fr);
  }

  .sel-hero-side {
    max-width: none;
    margin-left: 0;
  }
}

@media (max-width: 640px) {
  .sel-hero,
  .sel-panel,
  .sel-note,
  .sel-guide {
    padding: 18px;
    border-radius: 24px;
  }

  .sel-hero-copy h1 {
    font-size: 34px;
  }
}
</style>
