import { createRouter, createWebHistory } from "vue-router";

import LoginPage from "../views/LoginPage.vue";
import RegisterPage from "../views/RegisterPage.vue";
import TodosPage from "../views/TodosPage.vue";
import { currentUser, restoreSession, setUnauthorizedHandler } from "../services/auth";

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: "/",
      redirect: "/todos"
    },
    {
      path: "/register",
      component: RegisterPage,
      meta: { guestOnly: true }
    },
    {
      path: "/login",
      component: LoginPage,
      meta: { guestOnly: true }
    },
    {
      path: "/todos",
      component: TodosPage,
      meta: { requiresAuth: true }
    }
  ]
});

restoreSession();
setUnauthorizedHandler(() => {
  void router.push("/login");
});

router.beforeEach((to) => {
  if (to.meta.requiresAuth && !currentUser.value) {
    return "/login";
  }
  if (to.meta.guestOnly && currentUser.value) {
    return "/todos";
  }
  return true;
});

export default router;

