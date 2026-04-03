import axios from "axios";
import { ref } from "vue";

export type UserInfo = {
  id: number;
  username: string;
};

export type LoginResponse = {
  accessToken: string;
  user: UserInfo;
};

const TOKEN_KEY = "democracy_todo_access_token";
const USER_KEY = "democracy_todo_user";

export const currentUser = ref<UserInfo | null>(null);
export const accessToken = ref<string>("");

let unauthorizedHandler: (() => void) | null = null;

export const api = axios.create({
  baseURL: "/api"
});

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
      unauthorizedHandler?.();
    }
    return Promise.reject(error);
  }
);

export function setUnauthorizedHandler(handler: () => void) {
  unauthorizedHandler = handler;
}

export function persistSession(token: string, user: UserInfo) {
  accessToken.value = token;
  currentUser.value = user;
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, JSON.stringify(user));
}

export function clearSession() {
  accessToken.value = "";
  currentUser.value = null;
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

export function restoreSession() {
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

