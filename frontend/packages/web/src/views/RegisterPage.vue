<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";

import { api, encryptPassword } from "../services/auth";

type UserInfo = {
  id: number;
  username: string;
};

const router = useRouter();
const loading = ref(false);
const error = ref("");
const success = ref("");
const form = ref({
  username: "",
  email: "",
  password: ""
});

async function registerUser() {
  error.value = "";
  success.value = "";
  loading.value = true;
  try {
    const encryptedPassword = await encryptPassword(form.value.password);
    const payload = {
      username: form.value.username.trim(),
      email: form.value.email.trim().toLowerCase(),
      encryptedPassword
    };
    const { data } = await api.post<UserInfo>("/users/register", payload);
    success.value = `用户 ${data.username} 注册成功，请登录`;
    form.value.password = "";
    setTimeout(() => {
      void router.push("/login");
    }, 500);
  } catch {
    error.value = "注册失败，请检查用户名是否已存在或参数是否正确";
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <div class="page">
    <header class="hero">
      <h1>tdvb</h1>
      <p>创建账号后即可参与待办投票与排序。</p>
    </header>
    <section class="panel auth-panel">
      <h2>注册</h2>
      <form class="auth-form" @submit.prevent="registerUser">
        <input v-model="form.username" placeholder="用户名（3-64位）" />
        <input v-model="form.email" type="email" placeholder="邮箱" />
        <input v-model="form.password" type="password" placeholder="密码（6-64位）" />
        <button type="submit" :disabled="loading">注册账号</button>
      </form>
      <p v-if="error" class="error">{{ error }}</p>
      <p v-if="success" class="success">{{ success }}</p>
      <p class="hint">已有账号？<RouterLink to="/login">去登录</RouterLink></p>
    </section>
  </div>
</template>
