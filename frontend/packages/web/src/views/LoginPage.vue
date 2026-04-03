<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";

import { api, persistSession } from "../services/auth";

type UserInfo = {
  id: number;
  username: string;
};

type LoginResponse = {
  accessToken: string;
  user: UserInfo;
};

const router = useRouter();
const loading = ref(false);
const error = ref("");
const form = ref({
  username: "",
  password: ""
});

async function loginUser() {
  error.value = "";
  loading.value = true;
  try {
    const payload = {
      username: form.value.username.trim(),
      password: form.value.password
    };
    const { data } = await api.post<LoginResponse>("/users/login", payload);
    persistSession(data.accessToken, data.user);
    form.value.password = "";
    await router.push("/todos");
  } catch {
    error.value = "登录失败，用户名或密码错误";
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <div class="page">
    <header class="hero">
      <h1>tdvb</h1>
      <p>登录后管理待办并查看投票优先级。</p>
    </header>
    <section class="panel auth-panel">
      <h2>登录</h2>
      <form class="auth-form" @submit.prevent="loginUser">
        <input v-model="form.username" placeholder="用户名" />
        <input v-model="form.password" type="password" placeholder="密码" />
        <button type="submit" :disabled="loading">登录</button>
      </form>
      <p v-if="error" class="error">{{ error }}</p>
      <p class="hint">还没有账号？<RouterLink to="/register">去注册</RouterLink></p>
    </section>
  </div>
</template>

