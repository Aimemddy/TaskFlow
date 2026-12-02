# TaskFlow · 个人任务管理系统

一个用来练手全栈开发的个人待办清单：浏览器里增删改查任务，数据落在 MySQL，关掉浏览器再打开数据还在。

前后端分离，后端手写 SQL（不依赖 ORM），目的是把「一次请求从点击走到数据库再回来」的每一层都看清楚。

| 层次 | 技术 |
| --- | --- |
| 前端 | Vue 3.5（`<script setup>`）· Vite 8 · Axios |
| 后端 | Java 17 · Spring Boot 4.1 · Spring MVC · Spring JDBC（`JdbcTemplate`）· Bean Validation |
| 数据库 | MySQL 8.0 · utf8mb4 |
| 测试 | JUnit 5 · `@SpringBootTest` |

## 功能

- 任务列表，按创建时间正序
- 新建任务（只填标题）
- 点击标题查看任务详情，详情中可填写备注
- 勾选完成 / 取消完成
- 修改标题（行内编辑）
- 删除任务（二次确认）
- 按「全部 / 未完成 / 已完成」筛选

## 目录结构

```text
java_development/
├── build-jar.ps1                        # 一键构建前后端合一的单 jar
├── TaskFlow/
│   ├── taskflow/                        # 后端
│   │   ├── src/main/java/io/github/bcning/taskflow/
│   │   │   ├── controller/              # REST 接口层：只做参数绑定和调用 Service
│   │   │   ├── service/                 # 业务规则、事务边界
│   │   │   ├── repository/              # JdbcTemplate + 手写参数化 SQL
│   │   │   ├── entity/                  # 与 tasks 表一一对应
│   │   │   ├── dto/                     # 请求体结构 + 校验注解
│   │   │   └── exception/               # 自定义异常 + 全局异常处理
│   │   ├── src/main/resources/
│   │   │   ├── application.yml          # 公共配置（不含密码）
│   │   │   └── application-local.yml.example
│   │   ├── src/test/java/               # 单元 / 集成测试
│   │   └── db/
│   │       ├── v1_init.sql              # 建库建表 + 示例数据
│   │       └── v2_add_note.sql          # 已有库增加备注字段
│   └── frontend/                        # 前端
│       └── src/
│           ├── App.vue                  # 应用外壳：只负责卡片容器
│           ├── views/TaskListView.vue   # 页面：组合下方子组件
│           ├── components/
│           │   ├── TaskHeader.vue       # 标题与统计
│           │   ├── TaskFilter.vue       # 全部 / 未完成 / 已完成
│           │   ├── TaskList.vue         # 加载态 / 空态 / 列表
│           │   ├── TaskForm.vue         # 新增任务
│           │   ├── TaskItem.vue         # 单条任务
│           │   └── TaskDetail.vue       # 任务详情与备注
│           ├── composables/useTasks.js  # 数据、校验、增删改查
│           ├── utils/format.js          # 时间格式化
│           └── api/taskApi.js           # 唯一的接口出口
└── TaskFlow文档/docs/TaskFlow开发第一版/  # 需求规格 / 系统设计 / 数据库设计 / ER 图
```

请求链路：浏览器 → Vite 代理 `/api` → `TaskController` → `TaskService` → `TaskRepository` → MySQL。

## 快速开始

### 环境要求

| 依赖 | 版本 |
| --- | --- |
| JDK | 17+ |
| Maven | 3.9+ |
| MySQL | 8.0+ |
| Node.js | `^20.19` 或 `>=22.12`（Vite 8 的要求） |

### 1. 初始化数据库

用 MySQL 客户端（IDEA 的 Database 面板、Navicat 或命令行）执行：

```sql
source TaskFlow/taskflow/db/v1_init.sql
```

脚本会创建 `taskflow` 库、`tasks` 表和 4 条示例数据。

如果数据库已经执行过旧版 `v1_init.sql`，只需要再执行一次：

```sql
source TaskFlow/taskflow/db/v2_add_note.sql
```

它会为 `tasks` 表增加可选的 `note` 备注字段。

### 2. 配置数据库密码

密码不放在仓库里。复制模板并填入你本机的密码：

```powershell
cd TaskFlow\taskflow\src\main\resources
copy application-local.yml.example application-local.yml
```

`application-local.yml` 已被 `.gitignore` 排除，不会被提交；`application.yml` 通过 `spring.config.import` 加载它。

### 3. 启动后端

```powershell
cd TaskFlow\taskflow
mvn spring-boot:run
```

服务在 <http://localhost:8080>。验证一下：

```powershell
curl http://localhost:8080/api/tasks
```

### 4. 启动前端

```powershell
cd TaskFlow\frontend
npm install
npm run dev
```

打开 <http://localhost:5173>。Vite 已把 `/api` 代理到 `8080`，开发阶段不需要额外配置跨域。

### 5. 打包成单 jar（可选）

开发时前后端分离；如果要打成**一个 jar** 直接运行，在仓库根目录执行：

```powershell
.\build-jar.ps1
```

脚本会先 `npm run build`，再由 Maven 在打包阶段把 `frontend/dist` 复制进 jar 的静态资源目录。产物在：

```text
TaskFlow/taskflow/target/taskflow-0.0.1-SNAPSHOT.jar
```

运行时指定一个不冲突的端口，例如：

```powershell
java -jar TaskFlow\taskflow\target\taskflow-0.0.1-SNAPSHOT.jar --server.port=8081
```

浏览器打开 <http://localhost:8081>。此时页面和 `/api` 由同一个 Spring Boot 服务提供，前端请求路径 `/api/` 是相对路径，不需要 Vite 代理。

> 打包前不需要手动复制 `dist`；如果 jar 里残留旧资源，停止运行中的后端后执行 `mvn clean package` 再打一次即可。

### 6. 跑测试

```powershell
cd TaskFlow\taskflow
mvn test
```

测试是 `@SpringBootTest` 集成测试，**需要本地 MySQL 已启动且库已建好**；带 `@Transactional` 的用例会自动回滚，不会污染数据。

## 接口一览

| 方法 | 路径 | 说明 | 成功响应 |
| --- | --- | --- | --- |
| `GET` | `/api/tasks?status=all\|active\|completed` | 列表，`status` 缺省为 `all` | `200` + 数组 |
| `GET` | `/api/tasks/{id}` | 单个任务 | `200` |
| `POST` | `/api/tasks` | 创建，body `{"title":"..."}` | `201` + `Location` 头 |
| `PUT` | `/api/tasks/{id}` | 改标题，body `{"title":"..."}` | `200` |
| `PATCH` | `/api/tasks/{id}/status` | 改状态，body `{"completed":true}` | `200` |
| `PATCH` | `/api/tasks/{id}/note` | 改备注，body `{"note":"..."}` | `200` |
| `DELETE` | `/api/tasks/{id}` | 删除 | `204` |

错误统一返回：

```json
{
  "timestamp": "2026-10-28T10:20:00",
  "status": 400,
  "error": "Bad Request",
  "message": "任务标题不能为空",
  "path": "/api/tasks"
}
```

标题规则：去首尾空白后 1~200 个字符。备注为选填，最多 1000 个字符。标题由前端即时提示、后端 `@Valid` + Service 复校验、数据库 `CHECK` 约束兜底；备注由前端 `maxlength` + 后端校验保证长度。

## 设计文档

写代码之前先定了接口契约和表结构，改代码前建议先读：

- [需求规格说明书](TaskFlow文档/docs/TaskFlow开发第一版/requirements.md)
- [系统设计说明书](TaskFlow文档/docs/TaskFlow开发第一版/system-design.md)
- [数据库设计](TaskFlow文档/docs/TaskFlow开发第一版/database-design.md)

## 已知限制

第一版刻意做小，以下都**没有**实现，属于后续迭代方向：

- 没有用户体系：单用户，无登录、无权限、无多租户隔离
- 没有分页、搜索、自定义排序
- 已支持前端 `dist` 与后端打成单 jar 本地运行；公网部署仍需认证、HTTPS、生产 profile
- 没有 CI，没有数据库迁移工具（当前靠 `db/v1_init.sql` 和 `db/v2_add_note.sql` 手工执行）
- 前端只有一个页面，未引入 Vue Router / Pinia（页面用 `views/TaskListView.vue` 组织，状态集中在 `composables/useTasks.js`）
