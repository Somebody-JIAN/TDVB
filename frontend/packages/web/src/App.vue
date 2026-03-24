<script setup lang="ts">
import axios from "axios";
import { onMounted, ref } from "vue";

type TodoItem = {
  id: number;
  title: string;
  completed: boolean;
  createdAt: string;
  updatedAt: string;
};

type UserInfo = {
  id: number;
  username: string;
};

type LoginResponse = {
  accessToken: string;
  user: UserInfo;
};

const TOKEN_KEY = "democracy_todo_access_token";
const USER_KEY = "democracy_todo_user";

const todos = ref<TodoItem[]>([]);
const newTitle = ref("");
const loading = ref(false);
const authLoading = ref(false);
const authError = ref("");
const authSuccess = ref("");
const registerForm = ref({
  username: "",
  password: ""
});
const loginForm = ref({
  username: "",
  password: ""
});
const currentUser = ref<UserInfo | null>(null);

const api = axios.create({
  baseURL: "/api"
});

const accessToken = ref<string>("");

api.interceptors.request.use((config) => {
  if (accessToken.value) {
    config.headers.Authorization = `Bearer ${accessToken.value}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error?.response?.status === 401) {
      clearSession();
      authError.value = "登录状态已过期，请重新登录";
    }
    return Promise.reject(error);
  }
);

function persistSession(token: string, user: UserInfo) {
  accessToken.value = token;
  currentUser.value = user;
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, JSON.stringify(user));
}

function clearSession() {
  accessToken.value = "";
  currentUser.value = null;
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
  todos.value = [];
}

function restoreSession() {
  const token = localStorage.getItem(TOKEN_KEY);
  const rawUser = localStorage.getItem(USER_KEY);
  if (!token || !rawUser) {
    return;
  }
  try {
    const user = JSON.parse(rawUser) as UserInfo;
    accessToken.value = token;
    currentUser.value = user;
  } catch {
    clearSession();
  }
}

async function loadTodos() {
  if (!currentUser.value) {
    todos.value = [];
    return;
  }
  loading.value = true;
  try {
    const { data } = await api.get<TodoItem[]>("/todos");
    todos.value = data;
  } finally {
    loading.value = false;
  }
}

function resetAuthMsg() {
  authError.value = "";
  authSuccess.value = "";
}

async function registerUser() {
  resetAuthMsg();
  authLoading.value = true;
  try {
    const payload = {
      username: registerForm.value.username.trim(),
      password: registerForm.value.password
    };
    const { data } = await api.post<UserInfo>("/users/register", payload);
    authSuccess.value = `用户 ${data.username} 注册成功`;
    registerForm.value.password = "";
  } catch (error) {
    authError.value = "注册失败，请检查用户名是否已存在或参数是否正确";
  } finally {
    authLoading.value = false;
  }
}

async function loginUser() {
  resetAuthMsg();
  authLoading.value = true;
  try {
    const payload = {
      username: loginForm.value.username.trim(),
      password: loginForm.value.password
    };
    const { data } = await api.post<LoginResponse>("/users/login", payload);
    persistSession(data.accessToken, data.user);
    authSuccess.value = `登录成功，当前用户：${data.user.username}`;
    loginForm.value.password = "";
    await loadTodos();
  } catch (error) {
    clearSession();
    authError.value = "登录失败，用户名或密码错误";
  } finally {
    authLoading.value = false;
  }
}

async function createTodo() {
  if (!currentUser.value) {
    authError.value = "请先登录后再添加待办";
    return;
  }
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

function logoutUser() {
  clearSession();
  resetAuthMsg();
  authSuccess.value = "已退出登录";
}

onMounted(() => {
  restoreSession();
  if (currentUser.value) {
    void loadTodos();
  }
});
</script>

<template>
  <div class="page">
    <header class="hero">
      <h1>democracyTodo</h1>
      <p>公开透明、可追踪的团队待办。</p>
    </header>

    <section class="panel">
      <h2>用户中心</h2>
      <p class="hint" v-if="currentUser">当前登录：{{ currentUser.username }} (ID: {{ currentUser.id }})</p>
      <button
        v-if="currentUser"
        class="logout"
        type="button"
        @click="logoutUser"
      >
        退出登录
      </button>
      <div class="auth-grid">
        <form class="auth-form" @submit.prevent="registerUser">
          <h3>注册</h3>
          <input v-model="registerForm.username" placeholder="用户名（3-64位）" />
          <input v-model="registerForm.password" type="password" placeholder="密码（6-64位）" />
          <button type="submit" :disabled="authLoading">添加用户</button>
        </form>
        <form class="auth-form" @submit.prevent="loginUser">
          <h3>登录</h3>
          <input v-model="loginForm.username" placeholder="用户名" />
          <input v-model="loginForm.password" type="password" placeholder="密码" />
          <button type="submit" :disabled="authLoading">用户登录</button>
        </form>
      </div>
      <p v-if="authError" class="error">{{ authError }}</p>
      <p v-if="authSuccess" class="success">{{ authSuccess }}</p>
    </section>

    <main class="panel">
      <h2>待办列表</h2>
      <form class="composer" @submit.prevent="createTodo">
        <input v-model="newTitle" placeholder="输入一条待办..." />
        <button type="submit">添加</button>
      </form>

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
    </main>
  </div>
</template>
