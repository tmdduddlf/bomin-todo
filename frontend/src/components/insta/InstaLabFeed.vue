<template>
  <section class="insta-feed">
    <article class="story-note-card">
      <div class="story-note-title">{{ store.view.selectedStory?.name }}</div>
      <div class="story-note-body">{{ store.view.selectedStory?.note }}</div>
    </article>

    <article v-for="item in store.board.feed" :key="item.id" class="feed-card">
      <header class="feed-header">
        <div class="feed-avatar">{{ item.userName.slice(0, 2).toUpperCase() }}</div>
        <div>
          <div class="feed-name">{{ item.userName }}</div>
          <div class="feed-place">{{ item.place }}</div>
        </div>
      </header>

      <div class="feed-image">
        <div class="feed-image-caption">{{ item.imageLabel }}</div>
      </div>

      <div class="feed-actions">
        <button
          class="feed-action"
          type="button"
          :aria-label="`좋아요-${item.id}`"
          @click="store.tools.toggleLike(item.id)"
        >
          {{ item.liked ? "♥" : "♡" }}
        </button>
        <button class="feed-action" type="button" aria-label="댓글">⌁</button>
        <button class="feed-action" type="button" aria-label="공유">↗</button>
      </div>

      <div class="feed-likes">좋아요 {{ item.likes }}개</div>
      <div class="feed-body">
        <strong>{{ item.userName }}</strong>
        <span>{{ item.body }}</span>
      </div>
      <div class="feed-tags">
        <span v-for="tag in item.tags" :key="tag" class="feed-tag">#{{ tag }}</span>
      </div>
    </article>
  </section>
</template>

<script setup lang="ts">
import { useInstaLabStore } from "../../stores/instaLab";

const store = useInstaLabStore();
</script>
