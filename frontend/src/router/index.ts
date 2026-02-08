import { createRouter, createWebHistory } from "vue-router";
import LoginPage from "../pages/LoginPage.vue";
import AdminUsersPage from "../pages/AdminUsersPage.vue";
import DashboardPage from "../pages/DashboardPage.vue";
import TimerPage from "../pages/TimerPage.vue";
import SuccessPage from "../pages/SuccessPage.vue";

const routes = [
  { path: "/login", component: LoginPage },
  { path: "/admin/users", component: AdminUsersPage },
  { path: "/", component: DashboardPage },
  { path: "/timer", component: TimerPage },
  { path: "/success", component: SuccessPage },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
