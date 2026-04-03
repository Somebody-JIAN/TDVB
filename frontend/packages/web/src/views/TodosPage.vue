<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";

import { api, clearSession, currentUser } from "../services/auth";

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
  clearSession();
  await router.push("/login");
}

onMounted(() => {
  void loadTodos();
});
</script>

<template>
  <div class="page">
    <header class="hero">
      <h1>tdvb</h1>
      <p>团队投票驱动的待办优先级管理。</p>
    </header>

    <section class="panel user-bar">
      <p class="hint">
        当前登录：{{ currentUser?.username }} (ID: {{ currentUser?.id }})
      </p>
      <button class="logout" type="button" @click="logoutUser">退出登录</button>
    </section>

    <main class="panel">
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
    </main>
  </div>
</template>

