import { ref } from "vue";

// [PATCH:insurance-premium-period-sheet] minimal router for new routes
const currentPath = ref(window.location.pathname);

const setPath = (path: string) => {
  if (currentPath.value === path) return;
  window.history.pushState({}, "", path);
  currentPath.value = path;
};

window.addEventListener("popstate", () => {
  currentPath.value = window.location.pathname;
});

export { currentPath, setPath };
