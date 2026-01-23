L1: code: <template>
L2: code: <section class="panel entry">
L3: code: <h2>시작 화면</h2>
L4: code: <p class="panel-sub">원하는 기능을 선택하세요.</p>
L5: code: <div class="entry-grid">
L6: code: <button class="entry-card entry-manual" @click="$emit('select', 'manual')">
L7: code: <span class="entry-eyebrow">Orders</span>
L8: code: <strong>무한매수</strong>
L9: code: <span class="entry-desc">주문 입력 도우미</span>
L10: code: </button>
L11: code: <button class="entry-card entry-todo" @click="$emit('select', 'todo')">
L12: code: <span class="entry-eyebrow">Tasks</span>
L13: code: <strong>투두</strong>
L14: code: <span class="entry-desc">오늘 할 일</span>
L15: code: </button>
L16: code: <button class="entry-card entry-admin" @click="$emit('select', 'admin')">
L17: code: <span class="entry-eyebrow">Admin</span>
L18: code: <strong>관리자</strong>
L19: code: <span class="entry-desc">패치북</span>
L20: code: </button>
L21: code: <button class="entry-card entry-llm" @click="$emit('select', 'llm')">
L22: code: <span class="entry-eyebrow">LLM</span>
L23: code: <strong>Continue 프록시</strong>
L24: code: <span class="entry-desc">스트리밍 데모</span>
L25: code: </button>
L26: code: </div>
L27: code: </section>
L28: code: </template>
L29: blank line
L30: code: <script setup lang="ts">
L31: code: // [PATCH:insurance-premium-period-sheet] entry selection for multi-service navigation
L32: variable definition: const emit = defineEmits<{
L33: code: (event: "select", value: "manual" | "todo" | "admin" | "llm"): void;
L34: code: }>();
L35: code: </script>
L36: blank line