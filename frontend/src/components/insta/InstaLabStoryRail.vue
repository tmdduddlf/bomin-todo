<template>
  <section class="insta-stories">
    <button
      v-for="story in svc.board.stories"
      :key="story.id"
      class="story-button"
      :class="{ 'is-active': story.id === svc.board.shell.selectedStoryId }"
      type="button"
      :aria-label="story.name"
      @click="svc.tools.selectStory(story.id)"
    >
      <span class="story-ring">
        <span>{{ story.emoji }}</span>
      </span>
      <span>{{ story.name }}</span>
    </button>
  </section>
</template>

<script setup lang="ts">
import { instaLabSvc } from "../../services/instaLabService";

const svc = instaLabSvc.getData();
</script>
