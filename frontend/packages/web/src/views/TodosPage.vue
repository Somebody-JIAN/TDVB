<script setup lang="ts">
import { onBeforeUnmount, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import { Plus, Setting } from "@element-plus/icons-vue";

import { api, clearSession, currentUser, encryptPassword } from "../services/auth";

type TodoItem = {
  id: number;
  title: string;
  detail?: string | null;
  priority?: number | null;
  todoGroupId?: number | null;
  todoGroupName?: string | null;
  completed: boolean;
  createdAt: string;
  updatedAt: string;
};

type TodoGroupOption = {
  id: number;
  name: string;
  description?: string | null;
  status: string;
  closeUser?: string | null;
};

type ActiveMenu = "todos" | "password";
const NEW_GROUP_OPTION = "__new_group__";

const router = useRouter();
const activeMenu = ref<ActiveMenu>("todos");

const todos = ref<TodoItem[]>([]);
const loading = ref(false);

const drawerVisible = ref(false);
const drawerWidth = ref(460);
const todoFormRef = ref<FormInstance>();
const todoSubmitting = ref(false);
const todoGroups = ref<TodoGroupOption[]>([]);
const groupDialogVisible = ref(false);
const groupSubmitting = ref(false);
const todoForm = reactive({
  summary: "",
  detail: "",
  priority: 3,
  todoGroupId: null as number | string | null
});
const todoRules: FormRules<typeof todoForm> = {
  summary: [
    { required: true, message: "请输入简介", trigger: "blur" },
    { max: 255, message: "简介最多 255 字", trigger: "blur" }
  ],
  priority: [{ required: true, message: "请选择优先级", trigger: "change" }],
  todoGroupId: [{ required: true, message: "请选择所属代办计划", trigger: "change" }]
};

const groupFormRef = ref<FormInstance>();
const groupForm = reactive({
  name: "",
  description: ""
});
const groupRules: FormRules<typeof groupForm> = {
  name: [
    { required: true, message: "请输入代办计划名称", trigger: "blur" },
    { max: 128, message: "名称最多 128 字", trigger: "blur" }
  ],
  description: [{ max: 512, message: "描述最多 512 字", trigger: "blur" }]
};

const passwordLoading = ref(false);
const passwordFormRef = ref<FormInstance>();
const passwordForm = reactive({
  oldPassword: "",
  newPassword: "",
  confirmPassword: ""
});

const passwordRules: FormRules<typeof passwordForm> = {
  oldPassword: [{ required: true, message: "请输入旧密码", trigger: "blur" }],
  newPassword: [
    { required: true, message: "请输入新密码", trigger: "blur" },
    { min: 6, max: 64, message: "密码长度需在 6-64 位", trigger: "blur" }
  ],
  confirmPassword: [
    { required: true, message: "请再次输入新密码", trigger: "blur" },
    {
      validator: (_rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error("两次输入的新密码不一致"));
          return;
        }
        callback();
      },
      trigger: "blur"
    }
  ]
};

function normalizeDrawerWidth(input: number): number {
  const maxWidth = Math.min(840, window.innerWidth - 72);
  return Math.max(360, Math.min(input, maxWidth));
}

function onDrawerResizeMove(event: MouseEvent) {
  drawerWidth.value = normalizeDrawerWidth(window.innerWidth - event.clientX);
}

function stopDrawerResize() {
  window.removeEventListener("mousemove", onDrawerResizeMove);
  window.removeEventListener("mouseup", stopDrawerResize);
}

function startDrawerResize(event: MouseEvent) {
  event.preventDefault();
  window.addEventListener("mousemove", onDrawerResizeMove);
  window.addEventListener("mouseup", stopDrawerResize);
}

function resetTodoForm() {
  todoForm.summary = "";
  todoForm.detail = "";
  todoForm.priority = 3;
  todoForm.todoGroupId = null;
  todoFormRef.value?.clearValidate();
}

async function openCreateDrawer() {
  await loadTodoGroups();
  resetTodoForm();
  drawerVisible.value = true;
}

async function loadTodos() {
  loading.value = true;
  try {
    const { data } = await api.get<TodoItem[]>("/todos");
    todos.value = data;
  } catch {
    ElMessage.error("加载待办失败，请稍后重试");
  } finally {
    loading.value = false;
  }
}

async function createTodo() {
  if (!todoFormRef.value) {
    return;
  }
  const valid = await todoFormRef.value.validate().catch(() => false);
  if (!valid) {
    return;
  }

  todoSubmitting.value = true;
  try {
    await api.post("/todos", {
      summary: todoForm.summary.trim(),
      detail: todoForm.detail.trim() || null,
      priority: todoForm.priority,
      todoGroupId: todoForm.todoGroupId
    });
    drawerVisible.value = false;
    await loadTodos();
    ElMessage.success("添加成功");
  } catch {
    ElMessage.error("添加待办失败");
  } finally {
    todoSubmitting.value = false;
  }
}

async function loadTodoGroups() {
  try {
    const { data } = await api.get<TodoGroupOption[]>("/todo-groups/open");
    todoGroups.value = data;
  } catch {
    ElMessage.error("加载代办计划失败");
  }
}

function onTodoGroupChange(value: number | string | null) {
  if (value === NEW_GROUP_OPTION) {
    todoForm.todoGroupId = null;
    openCreateGroupDialog();
  }
}

function openCreateGroupDialog() {
  groupForm.name = "";
  groupForm.description = "";
  groupFormRef.value?.clearValidate();
  groupDialogVisible.value = true;
}

async function createTodoGroup() {
  if (!groupFormRef.value) {
    return;
  }
  const valid = await groupFormRef.value.validate().catch(() => false);
  if (!valid) {
    return;
  }
  groupSubmitting.value = true;
  try {
    const { data } = await api.post<TodoGroupOption>("/todo-groups", {
      name: groupForm.name.trim(),
      description: groupForm.description.trim() || null
    });
    groupDialogVisible.value = false;
    await loadTodoGroups();
    todoForm.todoGroupId = data.id;
    ElMessage.success("代办计划创建成功");
  } catch {
    ElMessage.error("创建代办计划失败");
  } finally {
    groupSubmitting.value = false;
  }
}

async function toggleTodo(todo: TodoItem) {
  try {
    await api.patch(`/todos/${todo.id}`, { completed: !todo.completed });
    await loadTodos();
  } catch {
    ElMessage.error("更新待办失败");
  }
}

async function removeTodo(todo: TodoItem) {
  try {
    await api.delete(`/todos/${todo.id}`);
    await loadTodos();
    ElMessage.success("删除成功");
  } catch {
    ElMessage.error("删除待办失败");
  }
}

async function logoutUser() {
  clearSession();
  await router.push("/login");
}

function onUserCommand(command: "password" | "logout") {
  if (command === "password") {
    activeMenu.value = "password";
    return;
  }
  void logoutUser();
}

async function submitChangePassword() {
  if (!passwordFormRef.value) {
    return;
  }
  const valid = await passwordFormRef.value.validate().catch(() => false);
  if (!valid) {
    return;
  }

  passwordLoading.value = true;
  try {
    const encryptedOldPassword = await encryptPassword(passwordForm.oldPassword);
    const encryptedNewPassword = await encryptPassword(passwordForm.newPassword);
    await api.patch("/users/password", {
      encryptedOldPassword,
      encryptedNewPassword
    });
    ElMessage.success("密码修改成功，请重新登录");
    await logoutUser();
  } catch {
    ElMessage.error("修改失败，请检查旧密码是否正确");
  } finally {
    passwordLoading.value = false;
  }
}

onMounted(() => {
  void loadTodos();
  void loadTodoGroups();
});

onBeforeUnmount(() => {
  stopDrawerResize();
});
</script>

<template>
  <el-container class="dashboard-shell">
    <el-aside width="220px" class="dashboard-aside">
      <div class="aside-top">
        <el-menu :default-active="activeMenu" class="left-menu">
          <el-menu-item index="todos" @click="activeMenu = 'todos'">待办事项</el-menu-item>
        </el-menu>
      </div>
      <div class="aside-bottom">
        <el-dropdown trigger="click" placement="right-start" @command="onUserCommand">
          <span class="user-link">
            <el-icon><Setting /></el-icon>
            {{ currentUser?.username || "用户" }}
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="password">修改密码</el-dropdown-item>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-aside>

    <el-main class="dashboard-main">
      <el-card v-if="activeMenu === 'todos'" class="content-card">
        <template #header>
          <div class="card-header">待办事项</div>
        </template>

        <div class="todo-creator">
          <el-button type="primary" :icon="Plus" @click="openCreateDrawer">添加待办</el-button>
        </div>

        <div class="todo-list">
          <el-empty v-if="!loading && todos.length === 0" description="还没有待办，先创建第一条" />
          <el-skeleton v-else-if="loading" animated :rows="5" />
          <div v-else class="todo-items">
            <div v-for="todo in todos" :key="todo.id" class="todo-item">
              <div class="todo-main">
              <div class="todo-title-row">
                <el-checkbox :model-value="todo.completed" @change="() => toggleTodo(todo)" />
                <span :class="{ done: todo.completed }">{{ todo.title }}</span>
                <el-tag v-if="todo.priority" size="small" type="warning">P{{ todo.priority }}</el-tag>
                <el-tag v-if="todo.todoGroupName" size="small" type="info">{{ todo.todoGroupName }}</el-tag>
              </div>
              <p v-if="todo.detail" class="todo-detail">{{ todo.detail }}</p>
            </div>
              <el-button type="danger" plain @click="removeTodo(todo)">删除</el-button>
            </div>
          </div>
        </div>

        <el-drawer v-model="drawerVisible" direction="rtl" :size="`${drawerWidth}px`" title="添加待办事项">
          <div class="drawer-resize-handle" @mousedown="startDrawerResize" />
          <el-form ref="todoFormRef" :model="todoForm" :rules="todoRules" label-position="top" class="todo-drawer-form">
            <el-form-item label="简介" prop="summary">
              <el-input v-model="todoForm.summary" maxlength="255" show-word-limit placeholder="请输入简介" />
            </el-form-item>
            <el-form-item label="详情">
              <el-input
                v-model="todoForm.detail"
                type="textarea"
                :rows="6"
                maxlength="2000"
                show-word-limit
                placeholder="请输入详情"
              />
            </el-form-item>
            <el-form-item label="优先级" prop="priority">
              <el-select v-model="todoForm.priority" placeholder="请选择优先级" style="width: 100%">
                <el-option :value="1" label="P1 - 最高" />
                <el-option :value="2" label="P2 - 高" />
                <el-option :value="3" label="P3 - 中" />
                <el-option :value="4" label="P4 - 低" />
                <el-option :value="5" label="P5 - 最低" />
              </el-select>
            </el-form-item>
            <el-form-item label="所属代办计划" prop="todoGroupId">
              <el-select
                v-model="todoForm.todoGroupId"
                placeholder="请选择所属代办计划"
                style="width: 100%"
                @change="onTodoGroupChange"
              >
                <el-option
                  v-for="group in todoGroups"
                  :key="group.id"
                  :label="group.name"
                  :value="group.id"
                />
                <el-option :value="NEW_GROUP_OPTION" label="+ 新建代办计划" />
              </el-select>
            </el-form-item>
          </el-form>
          <template #footer>
            <div class="drawer-footer">
              <el-button @click="drawerVisible = false">取消</el-button>
              <el-button type="primary" :loading="todoSubmitting" @click="createTodo">确认添加</el-button>
            </div>
          </template>
        </el-drawer>

        <el-dialog v-model="groupDialogVisible" title="新建代办计划" width="440px">
          <el-form ref="groupFormRef" :model="groupForm" :rules="groupRules" label-position="top">
            <el-form-item label="名称" prop="name">
              <el-input v-model="groupForm.name" maxlength="128" show-word-limit placeholder="请输入计划名称" />
            </el-form-item>
            <el-form-item label="描述" prop="description">
              <el-input
                v-model="groupForm.description"
                type="textarea"
                :rows="4"
                maxlength="512"
                show-word-limit
                placeholder="请输入计划描述"
              />
            </el-form-item>
          </el-form>
          <template #footer>
            <div class="drawer-footer">
              <el-button @click="groupDialogVisible = false">取消</el-button>
              <el-button type="primary" :loading="groupSubmitting" @click="createTodoGroup">创建</el-button>
            </div>
          </template>
        </el-dialog>
      </el-card>

      <el-card v-else class="content-card">
        <template #header>
          <div class="card-header">修改密码</div>
        </template>
        <el-form
          ref="passwordFormRef"
          :model="passwordForm"
          :rules="passwordRules"
          label-position="top"
          class="password-form"
        >
          <el-form-item label="旧密码" prop="oldPassword">
            <el-input v-model="passwordForm.oldPassword" show-password maxlength="64" placeholder="请输入旧密码" />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="passwordForm.newPassword" show-password maxlength="64" placeholder="请输入新密码" />
          </el-form-item>
          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input
              v-model="passwordForm.confirmPassword"
              show-password
              maxlength="64"
              placeholder="请再次输入新密码"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="passwordLoading" @click="submitChangePassword">确认修改</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </el-main>
  </el-container>
</template>
