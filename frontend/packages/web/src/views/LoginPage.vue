<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";

import { api, encryptPassword, loadPublicKey, persistSession } from "../services/auth";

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
    const encryptedPassword = await encryptPassword(form.value.password);
    const payload = {
      username: form.value.username.trim(),
      encryptedPassword
    };
    const { data } = await api.post<LoginResponse>("/users/login", payload);
    persistSession(data.accessToken, data.user);
    form.value.password = "";
    await router.push("/main");
  } catch (err: unknown) {
    const message = err instanceof Error ? err.message : "";
    error.value = message ? `登录失败：${message}` : "登录失败，请检查账号密码或加密服务状态";
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  void loadPublicKey();
});
</script>

<template>
  <div class="page">
    <header class="hero">
      <h1>TDVB</h1>
      <p>投票式代办事项管理</p>
    </header>
    <section class="panel auth-panel">
      <h2>登录</h2>
      <form class="auth-form" @submit.prevent="loginUser">
        <input v-model="form.username" maxlength="128" placeholder="请输入邮箱" />
        <input v-model="form.password" type="password" maxlength="64" placeholder="密码" />
        <button type="submit" :disabled="loading">登录</button>
      </form>
      <p v-if="error" class="error">{{ error }}</p>
    </section>
  </div>
</template>
