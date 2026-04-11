<template>
  <section class="page checkbox-page">
    <header class="checkbox-hero">
      <div class="checkbox-hero-copy">
        <div class="eyebrow">CHECKBOX LAB</div>
        <h1>체크박스 패턴 샘플</h1>
        <p>
          화면 상태는 모두 서비스 TS에서 관리하고, 뷰는 데이터를 받아 그리는 데 집중합니다.
          변경 허용, 변경 복원, 복원 후 API 호출 3가지 케이스를 한 화면에 모았습니다.
        </p>
      </div>

      <div class="checkbox-hero-side">
        <div class="hero-chip">src {{ ui.src }}</div>
        <div class="hero-chip" :class="{ 'is-live': ui.loading }">
          {{ ui.loading ? "API 진행중" : "API 대기중" }}
        </div>
        <button class="button-ghost" type="button" @click="goDash">대시보드</button>
      </div>
    </header>

    <section class="checkbox-layout">
      <section class="checkbox-panel">
        <div class="panel-head">
          <div>
            <div class="panel-kicker">Pattern</div>
            <h2>체크박스 목록</h2>
          </div>
          <span class="panel-badge">{{ boxList.length }} items</span>
        </div>

        <div class="checkbox-body">
          <AppCheckBox
            v-for="box in boxList"
            :key="box.id"
            :box="box"
            @chg="onChg"
          />
        </div>
      </section>

      <aside class="checkbox-side">
        <section class="checkbox-note">
          <div class="panel-kicker">Flow</div>
          <h3>현재 상태</h3>
          <p>{{ ui.msg }}</p>
        </section>

        <section class="checkbox-guide">
          <div class="panel-kicker">Mode</div>
          <h3>동작 규칙</h3>

          <article
            v-for="guide in guideList"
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
import { watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import AppCheckBox from "../components/common/AppCheckBox.vue";
import { boxList, chg, guideList, setSrc, ui } from "../services/checkboxPageService";

const route = useRoute();
const router = useRouter();

watch(
  function () {
    return route.query.src;
  },
  function (src) {
    setSrc(src);
  },
  {
    immediate: true,
  },
);

function onChg(id: string, val: string[]) {
  void chg(id, val);
}

function goDash() {
  router.push("/");
}
</script>

<style scoped>
.checkbox-page {
  display: grid;
  gap: 20px;
  padding-bottom: 80px;
  width: 100%;
}

.checkbox-hero {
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

.checkbox-hero-copy {
  display: grid;
  gap: 8px;
}

.checkbox-hero-copy h1 {
  margin: 2px 0 4px;
  font-size: clamp(34px, 5vw, 54px);
  line-height: 0.98;
  letter-spacing: -0.03em;
}

.checkbox-hero-copy p {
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

.checkbox-hero-side {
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

.checkbox-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(300px, 0.75fr);
  gap: 20px;
}

.checkbox-panel,
.checkbox-note,
.checkbox-guide {
  padding: 20px;
  border: 3px solid #102216;
  border-radius: 28px;
  background: #fff;
  box-shadow: 8px 8px 0 rgba(16, 34, 22, 0.14);
}

.checkbox-side {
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
.checkbox-note h3,
.checkbox-guide h3 {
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

.checkbox-body {
  display: grid;
  gap: 18px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.checkbox-note {
  display: grid;
  gap: 8px;
}

.checkbox-note p {
  margin: 0;
  color: #3d4f44;
  line-height: 1.55;
}

.checkbox-guide {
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
  .checkbox-layout {
    grid-template-columns: minmax(0, 1fr);
  }

  .checkbox-side {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 860px) {
  .checkbox-hero,
  .checkbox-body,
  .checkbox-side {
    grid-template-columns: minmax(0, 1fr);
  }

  .checkbox-hero-side {
    max-width: none;
    margin-left: 0;
  }
}

@media (max-width: 640px) {
  .checkbox-hero,
  .checkbox-panel,
  .checkbox-note,
  .checkbox-guide {
    padding: 18px;
    border-radius: 24px;
  }

  .checkbox-hero-copy h1 {
    font-size: 34px;
  }
}
</style>
