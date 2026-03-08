<template>
  <section class="insta-stories">
    <button
      v-for="story in store.board.stories"
      :key="story.id"
      class="story-button"
      :class="{ 'is-active': story.id === store.board.shell.selectedStoryId }"
      type="button"
      :aria-label="story.name"
      @click="store.tools.selectStory(story.id)"
    >
      <span class="story-ring">
        <span>{{ story.emoji }}</span>
      </span>
      <span>{{ story.name }}</span>
    </button>
  </section>
</template>

<script setup lang="ts">
import { useInstaLabStore } from "../../stores/instaLab";

const store = useInstaLabStore();
</script>
