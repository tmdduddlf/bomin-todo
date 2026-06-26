import { createRouter, createWebHistory } from "vue-router";
import LoginPage from "../pages/LoginPage.vue";
import AdminUsersPage from "../pages/AdminUsersPage.vue";
import DashboardPage from "../pages/DashboardPage.vue";
import TimerPage from "../pages/TimerPage.vue";
import SuccessPage from "../pages/SuccessPage.vue";
import UwSimulationPage from "../pages/UwSimulationPage.vue";
import UwOtherProductPage from "../pages/UwOtherProductPage.vue";
import PremiumCalculatorPage from "../pages/PremiumCalculatorPage.vue";
import PremiumCalculatorPackagesPage from "../pages/PremiumCalculatorPackagesPage.vue";
import InstaLabPage from "../pages/InstaLabPage.vue";
import SelectPage from "../pages/SelectPage.vue";
import RadioPage from "../pages/RadioPage.vue";
import CheckboxPage from "../pages/CheckboxPage.vue";
import MandaTreatySandboxPage from "../pages/MandaTreatySandboxPage.vue";

const routes = [
  { path: "/login", component: LoginPage },
  { path: "/admin/users", component: AdminUsersPage },
  { path: "/", component: DashboardPage },
  { path: "/timer", component: TimerPage },
  { path: "/success", component: SuccessPage },
  { path: "/uw-sim", component: UwSimulationPage },
  { path: "/uw-other-product", component: UwOtherProductPage },
  { path: "/premium-calculator", component: PremiumCalculatorPage },
  { path: "/premium-calculator-packages", component: PremiumCalculatorPackagesPage },
  { path: "/insta-lab", component: InstaLabPage },
  { path: "/select-page", component: SelectPage, meta: { shell: "wide" } },
  { path: "/sandbox/manda-treaty", component: MandaTreatySandboxPage, meta: { shell: "wide" } },
  { path: "/radio-page", component: RadioPage, meta: { shell: "wide" } },
  { path: "/checkbox-page", component: CheckboxPage, meta: { shell: "wide" } },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
