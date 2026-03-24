# TDVB 构建与启动说明

本文档说明 `tdvb` 的工程结构、前后端构建与启动方式，以及第三方配置（MySQL、JWT）如何配置。

## 1. 工程结构（B/S 架构）

`tdvb` 使用 Maven 聚合工程管理前后端：

```text
tdvb
├── backend
│   └── app                 # Spring Boot 后端（API、鉴权、数据访问）
├── frontend
│   └── packages
│       └── web             # Vue 3 + Vite 前端
├── pom.xml                 # 根聚合 POM（统一模块）
└── BUILD.md
```

## 2. 环境要求

- JDK: `21`
- Node.js: 建议 `>= 18`（项目里使用了 `pnpm`/`vite`）
- Maven: 推荐直接用项目自带 `./mvnw`
- MySQL: `8.x`

## 3. 后端如何构建与启动

### 3.1 构建后端

在项目根目录执行：

```bash
./mvnw -pl backend/app -DskipTests compile
```

### 3.2 启动后端

方式一（推荐，根目录执行）：

```bash
./mvnw -pl backend/app spring-boot:run
```

方式二（进入模块目录）：

```bash
cd backend/app
../../mvnw spring-boot:run
```

默认端口：`8081`

## 4. 前端如何构建与启动

### 4.1 安装依赖

```bash
cd frontend
npm install
```

### 4.2 启动开发模式

```bash
npm run dev
```

默认前端地址：`http://localhost:5173`  
开发环境会通过 Vite 代理将 `/api` 请求转发到后端 `http://localhost:8081`。

### 4.3 构建生产包

```bash
cd frontend
npm run build
```

构建产物在：`frontend/packages/web/dist`

## 5. 第三方配置如何配置

核心配置文件：

- `backend/app/src/main/resources/application.yml`

### 5.1 MySQL 配置

在 `spring.datasource` 下配置数据库连接：

```yaml
spring:
  datasource:
    url: jdbc:mysql://<host>:<port>/<database>?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: <db_user>
    password: <db_password>
    driver-class-name: com.mysql.cj.jdbc.Driver
```

当前项目已配置默认值（见 `application.yml`），可按部署环境修改。

### 5.2 JPA 配置

`tdvb` 使用 JPA 自动维护表结构（开发阶段）：

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
```

生产环境建议改为更稳妥的迁移方案（如 Flyway）。

### 5.3 JWT 配置

在 `security.jwt` 下配置：

```yaml
security:
  jwt:
    secret: <your_jwt_secret>
    expiration-seconds: 86400
```

- `secret` 必须足够复杂且妥善保管。
- `expiration-seconds` 为访问令牌有效期（秒）。

## 6. 联调与验收建议

1. 启动 MySQL，确保数据库可连通。  
2. 启动后端，确认 `8081` 正常监听。  
3. 启动前端，访问 `5173`。  
4. 先调用注册/登录，再创建 Todo，验证“按用户隔离”的数据访问是否正确。  
