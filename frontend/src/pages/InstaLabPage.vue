<template>
  <section class="page insta-lab-page">
    <header class="insta-shell">
      <InstaLabTopBar />
      <InstaLabStoryRail />
      <article class="profile-card">
        <div class="profile-avatar" :style="{ background: store.board.profile.accent }"></div>
        <div class="profile-copy">
          <div class="profile-handle">{{ store.board.profile.handle }}</div>
          <div class="profile-role">{{ store.board.profile.role }}</div>
          <div class="profile-metrics">
            <span>팔로워 {{ store.board.profile.followers }}</span>
            <span>팔로잉 {{ store.board.profile.following }}</span>
            <span>현재탭 {{ store.view.activeNav?.label }}</span>
          </div>
        </div>
      </article>
      <InstaLabFeed />
      <InstaLabBottomBar />
    </header>
    <InstaLabComposer />
  </section>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import InstaLabBottomBar from "../components/insta/InstaLabBottomBar.vue";
import InstaLabComposer from "../components/insta/InstaLabComposer.vue";
import InstaLabFeed from "../components/insta/InstaLabFeed.vue";
import InstaLabStoryRail from "../components/insta/InstaLabStoryRail.vue";
import InstaLabTopBar from "../components/insta/InstaLabTopBar.vue";
import { useInstaLabStore } from "../stores/instaLab";

const store = useInstaLabStore();

onMounted(() => {
  store.tools.hydrate();
});
</script>

<style scoped>
.insta-lab-page {
  padding-bottom: 110px;
}

.insta-shell {
  display: grid;
  gap: 16px;
}

.profile-card {
  display: grid;
  grid-template-columns: 72px 1fr;
  gap: 14px;
  align-items: center;
  padding: 18px;
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.92);
  border: 2px solid rgba(16, 34, 22, 0.08);
  box-shadow: var(--shadow-soft);
}

.profile-avatar {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  border: 3px solid #fff;
  box-shadow: 0 0 0 3px rgba(16, 34, 22, 0.8);
}

.profile-copy {
  display: grid;
  gap: 4px;
}

.profile-handle {
  font-size: 20px;
  font-weight: 900;
}

.profile-role {
  color: var(--color-muted);
  font-size: 13px;
  text-transform: lowercase;
}

.profile-metrics {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  font-size: 12px;
  font-weight: 700;
}

:deep(.insta-topbar) {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 12px;
  align-items: center;
}

:deep(.insta-wordmark) {
  font-size: 32px;
  font-weight: 900;
  line-height: 1;
  letter-spacing: -0.04em;
}

:deep(.insta-subtitle) {
  margin-top: 6px;
  color: var(--color-muted);
  font-size: 13px;
}

:deep(.insta-lab-label) {
  margin-top: 6px;
  font-size: 13px;
  font-weight: 800;
  color: #833ab4;
}

:deep(.insta-top-actions) {
  display: flex;
  gap: 8px;
}

:deep(.insta-icon-button) {
  min-width: 48px;
  height: 48px;
  border: none;
  border-radius: 18px;
  padding: 0 14px;
  background: #fff;
  font-weight: 800;
  box-shadow: var(--shadow-soft);
  cursor: pointer;
}

:deep(.insta-stories) {
  display: grid;
  grid-auto-flow: column;
  grid-auto-columns: minmax(82px, 1fr);
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 4px;
}

:deep(.story-button) {
  display: grid;
  gap: 8px;
  justify-items: center;
  background: transparent;
  border: none;
  color: var(--color-ink);
  font-weight: 700;
  cursor: pointer;
}

:deep(.story-ring) {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  padding: 3px;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #833ab4, #fd1d1d, #fcb045);
}

:deep(.story-ring span) {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: #fff;
  font-size: 28px;
}

:deep(.story-button.is-active .story-ring) {
  box-shadow: 0 0 0 4px rgba(16, 34, 22, 0.12);
}

:deep(.insta-feed) {
  display: grid;
  gap: 18px;
}

:deep(.story-note-card) {
  padding: 16px;
  border-radius: 24px;
  background: linear-gradient(135deg, rgba(131, 58, 180, 0.18), rgba(252, 176, 69, 0.22));
  border: 1px solid rgba(16, 34, 22, 0.08);
}

:deep(.story-note-title) {
  font-weight: 900;
  margin-bottom: 6px;
}

:deep(.story-note-body) {
  font-size: 14px;
  line-height: 1.5;
}

:deep(.feed-card) {
  display: grid;
  gap: 12px;
}

:deep(.feed-header) {
  display: flex;
  align-items: center;
  gap: 10px;
}

:deep(.feed-avatar) {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  background: linear-gradient(135deg, #833ab4, #fcb045);
  color: #fff;
  display: grid;
  place-items: center;
  font-size: 12px;
  font-weight: 900;
}

:deep(.feed-name) {
  font-weight: 800;
}

:deep(.feed-place) {
  color: var(--color-muted);
  font-size: 12px;
}

:deep(.feed-image) {
  aspect-ratio: 1 / 1;
  border-radius: 30px;
  background:
    radial-gradient(circle at 20% 20%, rgba(255, 255, 255, 0.34), transparent 20%),
    linear-gradient(135deg, #833ab4 0%, #fd1d1d 45%, #fcb045 100%);
  display: grid;
  place-items: end start;
  padding: 18px;
  color: #fff;
  font-size: 22px;
  font-weight: 900;
  box-shadow: var(--shadow-soft);
}

:deep(.feed-image-caption) {
  max-width: 180px;
  line-height: 1.15;
}

:deep(.feed-actions) {
  display: flex;
  gap: 8px;
}

:deep(.feed-action) {
  width: 44px;
  height: 44px;
  border: none;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: var(--shadow-soft);
  cursor: pointer;
  font-size: 18px;
}

:deep(.feed-likes) {
  font-weight: 900;
}

:deep(.feed-body) {
  display: flex;
  gap: 8px;
  line-height: 1.5;
}

:deep(.feed-tags) {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

:deep(.feed-tag) {
  color: #833ab4;
  font-size: 13px;
  font-weight: 800;
}

:deep(.insta-bottom-bar) {
  position: sticky;
  bottom: 16px;
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;
  padding: 10px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(18px);
  box-shadow: var(--shadow-soft);
}

:deep(.insta-nav-button) {
  border: none;
  background: transparent;
  border-radius: 16px;
  padding: 10px 6px;
  display: grid;
  gap: 4px;
  justify-items: center;
  color: var(--color-muted);
  cursor: pointer;
  font-size: 11px;
  font-weight: 800;
}

:deep(.insta-nav-button.is-active) {
  background: rgba(131, 58, 180, 0.12);
  color: var(--color-ink);
}

:deep(.composer-backdrop) {
  position: fixed;
  inset: 0;
  display: flex;
  align-items: end;
  justify-content: center;
  padding: 20px;
  background: rgba(16, 34, 22, 0.26);
}

:deep(.composer-sheet) {
  width: min(420px, 100%);
  padding: 18px;
  border-radius: 28px;
  background: #fff;
  box-shadow: var(--shadow-soft);
  display: grid;
  gap: 12px;
}

:deep(.composer-title) {
  font-size: 18px;
  font-weight: 900;
}

:deep(.composer-textarea) {
  min-height: 120px;
  resize: none;
  border-radius: 18px;
  border: 2px solid rgba(16, 34, 22, 0.12);
  padding: 14px;
  font: inherit;
}

:deep(.composer-actions) {
  display: flex;
  gap: 10px;
}

:deep(.composer-submit) {
  width: auto;
  flex: 1;
}
</style>
