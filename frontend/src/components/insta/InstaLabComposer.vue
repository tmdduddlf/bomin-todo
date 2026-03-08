<template>
  <div v-if="store.board.shell.composerOpen" class="composer-backdrop" @click.self="store.tools.closeComposer">
    <section class="composer-sheet">
      <div class="composer-title">새 메모 올리기</div>
      <textarea
        class="composer-textarea"
        :value="store.board.shell.composerText"
        placeholder="오늘 연구한 프론트 패턴을 짧게 적어보세요."
        @input="store.tools.updateComposerText(($event.target as HTMLTextAreaElement).value)"
      />
      <div class="composer-actions">
        <button class="button-ghost" type="button" @click="store.tools.closeComposer">닫기</button>
        <button class="button-primary composer-submit" type="button" @click="store.tools.publishComposer">
          게시
        </button>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { useInstaLabStore } from "../../stores/instaLab";

const store = useInstaLabStore();
</script>
