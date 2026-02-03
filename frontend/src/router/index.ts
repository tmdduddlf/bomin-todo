import { createRouter, createWebHistory } from "vue-router";
import DashboardPage from "../pages/DashboardPage.vue";
import TimerPage from "../pages/TimerPage.vue";
import SuccessPage from "../pages/SuccessPage.vue";

const routes = [
  { path: "/", component: DashboardPage },
  { path: "/timer", component: TimerPage },
  { path: "/success", component: SuccessPage },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
