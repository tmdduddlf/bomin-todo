<template>
  <section class="panel todo">
    <div class="todo-header">
      <div>
        <h2>투두</h2>
        <p class="panel-sub">날짜별 할 일을 관리하세요.</p>
      </div>
      <label class="todo-date">
        <span>날짜</span>
        <input type="date" :value="selectedDate" @change="onDateChange" />
      </label>
    </div>

    <div class="todo-inputs">
      <input
        class="todo-new"
        type="text"
        placeholder="할 일을 입력하세요"
        :value="newTitle"
        @input="onTitleInput"
        @keyup.enter="addTodo"
      />
      <select class="todo-priority" :value="newPriority" @change="onPriorityChange">
        <option v-for="option in priorities" :key="option.value" :value="option.value">
          {{ option.label }}
        </option>
      </select>
      <button class="btn primary" @click="addTodo">추가</button>
    </div>

    <div v-if="store.error" class="alert error">
      <strong>오류</strong>
      <div>{{ store.error }}</div>
    </div>

    <div v-if="store.loading" class="muted">불러오는 중...</div>
    <div v-else-if="store.items.length === 0" class="empty">
      아직 투두가 없습니다. 첫 할 일을 추가하세요.
    </div>
    <ul v-else class="todo-list">
      <li v-for="todo in store.items" :key="todo.id" class="todo-item">
        <input type="checkbox" :checked="todo.completed" @change="toggle(todo)" />
        <input
          class="todo-title"
          :value="todo.title"
          @change="updateTitle(todo, $event)"
        />
        <select
          class="todo-priority"
          :value="todo.priority"
          @change="updatePriority(todo, $event)"
        >
          <option v-for="option in priorities" :key="option.value" :value="option.value">
            {{ option.label }}
          </option>
        </select>
        <button class="btn ghost" @click="remove(todo.id)">삭제</button>
      </li>
    </ul>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useTodoStore, type Todo } from "../stores/todos";

const store = useTodoStore();

const formatDate = (date: Date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};

const selectedDate = ref(formatDate(new Date()));
const newTitle = ref("");
const newPriority = ref<Todo["priority"]>("MEDIUM");

const priorities = [
  { value: "HIGH", label: "높음" },
  { value: "MEDIUM", label: "보통" },
  { value: "LOW", label: "낮음" },
];

const loadTodos = async () => {
  await store.fetchByDate(selectedDate.value);
};

const onDateChange = (event: Event) => {
  selectedDate.value = (event.target as HTMLInputElement).value;
  void loadTodos();
};

const onTitleInput = (event: Event) => {
  newTitle.value = (event.target as HTMLInputElement).value;
};

const onPriorityChange = (event: Event) => {
  newPriority.value = (event.target as HTMLSelectElement).value as Todo["priority"];
};

const addTodo = async () => {
  const title = newTitle.value.trim();
  if (!title) return;
  await store.addTodo(selectedDate.value, title, newPriority.value);
  newTitle.value = "";
};

const toggle = async (todo: Todo) => {
  await store.updateTodo(todo, { completed: !todo.completed });
};

const updateTitle = async (todo: Todo, event: Event) => {
  const title = (event.target as HTMLInputElement).value.trim();
  if (!title || title === todo.title) return;
  await store.updateTodo(todo, { title });
};

const updatePriority = async (todo: Todo, event: Event) => {
  const priority = (event.target as HTMLSelectElement).value as Todo["priority"];
  if (priority === todo.priority) return;
  await store.updateTodo(todo, { priority });
};

const remove = async (id: number) => {
  await store.deleteTodo(id);
};

onMounted(() => {
  void loadTodos();
});
</script>
