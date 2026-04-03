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

type PublicKeyResponse = {
  publicKey: string;
  publicKeyPem?: string;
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

function toPem(publicKey: string): string {
  if (publicKey.includes("BEGIN PUBLIC KEY")) {
    return publicKey;
  }
  const chunks = publicKey.match(/.{1,64}/g)?.join("\n") ?? publicKey;
  return `-----BEGIN PUBLIC KEY-----\n${chunks}\n-----END PUBLIC KEY-----`;
}

function pemToArrayBuffer(publicKey: string): ArrayBuffer {
  if (!publicKey || !publicKey.trim()) {
    throw new Error("Public key is empty");
  }
  const base64 = toPem(publicKey).replace("-----BEGIN PUBLIC KEY-----", "")
    .replace("-----END PUBLIC KEY-----", "")
    .replace(/\s+/g, "");
  const binary = atob(base64);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i += 1) {
    bytes[i] = binary.charCodeAt(i);
  }
  return bytes.buffer;
}

async function importPublicKey(publicKeyPem: string): Promise<CryptoKey> {
  if (!window.isSecureContext || !window.crypto?.subtle) {
    throw new Error("WebCrypto unavailable: please use HTTPS or localhost");
  }
  const keyData = pemToArrayBuffer(publicKeyPem);
  try {
    return await withTimeout(
      window.crypto.subtle.importKey(
        "spki",
        keyData,
        {
          name: "RSA-OAEP",
          hash: "SHA-256"
        },
        false,
        ["encrypt"]
      ),
      6000,
      "Import public key timeout"
    );
  } catch (error) {
    throw new Error(`Import public key failed: ${String(error)}`);
  }
}

export async function loadPublicKey(): Promise<string> {
  const { data } = await api.get<PublicKeyResponse>("/auth/public-key", { timeout: 6000 });
  return data.publicKeyPem ?? data.publicKey;
}

function arrayBufferToBase64(input: ArrayBuffer): string {
  const bytes = new Uint8Array(input);
  let binary = "";
  for (let i = 0; i < bytes.length; i += 1) {
    binary += String.fromCharCode(bytes[i]);
  }
  return btoa(binary);
}

export async function encryptPassword(rawPassword: string): Promise<string> {
  const publicKeyPem = await loadPublicKey();
  const publicKey = await importPublicKey(publicKeyPem);
  const plaintext = new TextEncoder().encode(rawPassword);
  const encrypted = await withTimeout(
    window.crypto.subtle.encrypt({ name: "RSA-OAEP" }, publicKey, plaintext),
    6000,
    "Encrypt password timeout"
  );
  return arrayBufferToBase64(encrypted);
}

function withTimeout<T>(promise: Promise<T>, ms: number, message: string): Promise<T> {
  return new Promise<T>((resolve, reject) => {
    const timer = window.setTimeout(() => reject(new Error(message)), ms);
    promise
      .then((value) => {
        window.clearTimeout(timer);
        resolve(value);
      })
      .catch((error) => {
        window.clearTimeout(timer);
        reject(error);
      });
  });
}
