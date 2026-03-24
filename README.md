# democracyTodo

`democracyTodo` 是一个 B/S 架构的待办系统骨架，目录组织和工程风格参考 `CordysCRM`：

- 根目录使用 Maven 聚合工程，统一管理 `backend` 与 `frontend`。
- `backend` 使用 Spring Boot 提供 REST API。
- `frontend` 使用 Vue 3 + Vite + pnpm workspace。

## 目录结构

```text
democracyTodo
├── backend
│   └── app
├── frontend
│   └── packages
│       └── web
└── pom.xml
```

## 启动开发

1. 启动后端

```bash
cd backend/app
mvn spring-boot:run
```

2. 启动前端

```bash
cd frontend
pnpm install
pnpm --filter @democracy/web dev
```

或使用 npm：

```bash
cd frontend
npm install
npm run dev
```

默认访问地址：

- 前端：http://localhost:5173
- 后端：http://localhost:8081

## 用户接口

- 注册：`POST /api/users/register`
- 登录：`POST /api/users/login`（返回 JWT）
- 当前用户：`GET /api/users/me`

请求示例：

```json
{
  "username": "demo",
  "password": "12345678"
}
```

登录响应示例：

```json
{
  "accessToken": "xxxxx.yyyyy.zzzzz",
  "user": {
    "id": 1,
    "username": "demo"
  }
}
```

除注册和登录外，其余 `/api/**` 接口都需要在请求头携带：

`Authorization: Bearer <accessToken>`
