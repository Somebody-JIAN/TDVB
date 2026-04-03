<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";

import { api, clearSession, currentUser, encryptPassword } from "../services/auth";

type TodoItem = {
  id: number;
  title: string;
  completed: boolean;
  createdAt: string;
  updatedAt: string;
};

const router = useRouter();
const todos = ref<TodoItem[]>([]);
const loading = ref(false);
const newTitle = ref("");
const error = ref("");
const activeMenu = ref<"todos" | "password">("todos");
const userMenuOpen = ref(false);
const passwordLoading = ref(false);
const passwordError = ref("");
const passwordSuccess = ref("");
const passwordForm = ref({
  oldPassword: "",
  newPassword: "",
  confirmPassword: ""
});

async function loadTodos() {
  loading.value = true;
  error.value = "";
  try {
    const { data } = await api.get<TodoItem[]>("/todos");
    todos.value = data;
  } catch {
    error.value = "加载待办失败，请稍后重试";
  } finally {
    loading.value = false;
  }
}

async function createTodo() {
  const title = newTitle.value.trim();
  if (!title) {
    return;
  }
  await api.post("/todos", { title });
  newTitle.value = "";
  await loadTodos();
}

async function toggleTodo(todo: TodoItem) {
  await api.patch(`/todos/${todo.id}`, { completed: !todo.completed });
  await loadTodos();
}

async function removeTodo(todo: TodoItem) {
  await api.delete(`/todos/${todo.id}`);
  await loadTodos();
}

async function logoutUser() {
  userMenuOpen.value = false;
  clearSession();
  await router.push("/login");
}

function openTodos() {
  activeMenu.value = "todos";
  userMenuOpen.value = false;
}

function openChangePassword() {
  activeMenu.value = "password";
  userMenuOpen.value = false;
  passwordError.value = "";
  passwordSuccess.value = "";
}

function toggleUserMenu() {
  userMenuOpen.value = !userMenuOpen.value;
}

async function submitChangePassword() {
  passwordError.value = "";
  passwordSuccess.value = "";

  const oldPassword = passwordForm.value.oldPassword.trim();
  const newPassword = passwordForm.value.newPassword.trim();
  const confirmPassword = passwordForm.value.confirmPassword.trim();

  if (!oldPassword || !newPassword) {
    passwordError.value = "请输入旧密码和新密码";
    return;
  }
  if (newPassword.length < 6) {
    passwordError.value = "新密码长度至少 6 位";
    return;
  }
  if (newPassword !== confirmPassword) {
    passwordError.value = "两次输入的新密码不一致";
    return;
  }

  passwordLoading.value = true;
  try {
    const encryptedOldPassword = await encryptPassword(oldPassword);
    const encryptedNewPassword = await encryptPassword(newPassword);
    await api.patch("/users/password", {
      encryptedOldPassword,
      encryptedNewPassword
    });
    passwordSuccess.value = "密码修改成功，正在退出登录";
    await logoutUser();
  } catch {
    passwordError.value = "修改失败，请检查旧密码是否正确";
  } finally {
    passwordLoading.value = false;
  }
}

onMounted(() => {
  void loadTodos();
});
</script>

<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="menu-top">
        <button
          class="menu-item"
          :class="{ active: activeMenu === 'todos' }"
          type="button"
          @click="openTodos"
        >
          爱办事项
        </button>
      </div>

      <div class="menu-bottom">
        <button class="user-button" type="button" @click="toggleUserMenu">
          {{ currentUser?.username || "用户" }}
        </button>
        <div v-if="userMenuOpen" class="submenu">
          <button type="button" @click="openChangePassword">修改密码</button>
          <button type="button" @click="logoutUser">退出登录</button>
        </div>
      </div>
    </aside>

    <main class="main-content">
      <section v-if="activeMenu === 'todos'" class="panel content-panel">
        <h2>待办列表</h2>
        <form class="composer" @submit.prevent="createTodo">
          <input v-model="newTitle" placeholder="输入一条待办..." />
          <button type="submit">添加</button>
        </form>

        <p v-if="error" class="error">{{ error }}</p>
        <p v-if="loading" class="hint">加载中...</p>
        <p v-else-if="todos.length === 0" class="hint">还没有待办，先创建第一条。</p>

        <ul v-else class="list">
          <li v-for="todo in todos" :key="todo.id" :class="{ completed: todo.completed }">
            <label>
              <input
                type="checkbox"
                :checked="todo.completed"
                @change="toggleTodo(todo)"
              />
              <span>{{ todo.title }}</span>
            </label>
            <button class="danger" type="button" @click="removeTodo(todo)">删除</button>
          </li>
        </ul>
      </section>

      <section v-else class="panel content-panel">
        <h2>修改密码</h2>
        <form class="auth-form" @submit.prevent="submitChangePassword">
          <input v-model="passwordForm.oldPassword" type="password" placeholder="请输入旧密码" />
          <input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" />
          <input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" />
          <button type="submit" :disabled="passwordLoading">确认修改</button>
        </form>
        <p v-if="passwordError" class="error">{{ passwordError }}</p>
        <p v-if="passwordSuccess" class="success">{{ passwordSuccess }}</p>
      </section>
    </main>
  </div>
</template>
