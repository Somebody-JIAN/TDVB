import axios from "axios";
import { ref } from "vue";
import JSEncrypt from "jsencrypt";

export type UserInfo = {
  id: number;
  username: string;
};

export type LoginResponse = {
  accessToken: string;
  user: UserInfo;
};

type PublicKeyResponse = {
  publicKey: string;
  publicKeyPem?: string;
};

const TOKEN_KEY = "democracy_todo_access_token";
const USER_KEY = "democracy_todo_user";
let cachedPublicKey: string | null = null;
let loadingPublicKeyPromise: Promise<string> | null = null;

export const currentUser = ref<UserInfo | null>(null);
export const accessToken = ref<string>("");

let unauthorizedHandler: (() => void) | null = null;

export const api = axios.create({
  baseURL: "/api"
});

api.interceptors.request.use((config) => {
  const url = config.url ?? "";
  const isPublicAuthApi = url.includes("/auth/public-key")
    || url.includes("/users/login")
    || url.includes("/users/register");
  if (accessToken.value && !isPublicAuthApi) {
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

function toPem(publicKey: string): string {
  if (publicKey.includes("BEGIN PUBLIC KEY")) {
    return publicKey;
  }
  const chunks = publicKey.match(/.{1,64}/g)?.join("\n") ?? publicKey;
  return `-----BEGIN PUBLIC KEY-----\n${chunks}\n-----END PUBLIC KEY-----`;
}

export async function loadPublicKey(): Promise<string> {
  if (cachedPublicKey) {
    return cachedPublicKey;
  }
  if (loadingPublicKeyPromise) {
    return loadingPublicKeyPromise;
  }
  loadingPublicKeyPromise = api
    .get<PublicKeyResponse>("/auth/public-key", { timeout: 6000 })
    .then(({ data }) => {
      cachedPublicKey = data.publicKeyPem ?? data.publicKey;
      return cachedPublicKey;
    })
    .finally(() => {
      loadingPublicKeyPromise = null;
    });
  return loadingPublicKeyPromise;
}

export async function encryptPassword(rawPassword: string): Promise<string> {
  const publicKey = toPem(await loadPublicKey());
  const encryptor = new JSEncrypt();
  encryptor.setPublicKey(publicKey);
  const encrypted = encryptor.encrypt(rawPassword);
  if (!encrypted) {
    throw new Error("Encrypt password failed");
  }
  return encrypted;
}

export function clearPublicKeyCache() {
  cachedPublicKey = null;
  loadingPublicKeyPromise = null;
}
