# TaskFlow 个人任务管理系统 — 第一版系统设计说明书

## 1. 文档信息

| 项目 | 内容 |
| --- | --- |
| 项目名称 | TaskFlow 个人任务管理系统 |
| 文档名称 | 第一版系统设计说明书 |
| 文档版本 | v0.1（第一版草案） |
| 编写日期 | 2026-10-28 |
| 关联文档 | `requirements.md`、`database-design.md` |
| 设计范围 | 第一版单用户版本，实现 FR-01～FR-07 |

---

## 2. 设计目标与设计原则

### 2.1 设计目标

1. **能跑通完整闭环**：浏览器操作 → HTTP 接口 → 业务处理 → MySQL 持久化 → 返回页面展示。
2. **结构清晰**：后端按 Controller / Service / Repository / Entity 分层，每层只做自己该做的事。
3. **便于初学者理解和修改**：不使用微服务、消息队列、Redis、ORM 高级特性等超出当前学习进度的技术。
4. **接口约定统一**：请求参数、响应结构、状态码、错误格式在所有接口中保持一致。
5. **为后续扩展留余地**：例如新增任务描述字段时，只需改表、Entity、DTO 和页面，不需要重构分层。

### 2.2 设计原则

| 原则 | 具体做法 |
| --- | --- |
| 简单优先 | 只有一张业务表、一个 Controller、一个 Service，不过度抽象 |
| 单一职责 | Controller 不写 SQL；Repository 不写业务规则；前端不判断数据库状态 |
| 契约先行 | 先确定接口路径、字段名和状态码，再写前后端代码 |
| 校验双层 | 前端做即时提示，后端做最终校验，数据库做兜底约束 |
| 显式优于隐式 | 时间字段、排序规则、状态取值都明确写出来 |
| 失败可预期 | 所有可预见的错误都有明确状态码和中文提示，不把异常直接抛给用户 |

---

## 3. 系统总体架构

### 3.1 架构说明

系统采用前后端分离的单体架构，共三层：

1. **前端（Vue 3 + Vite）**：运行在浏览器中，负责页面渲染、用户交互、表单校验和调用接口。
2. **后端（Java 17 + Spring Boot）**：对外提供 REST API，负责参数校验、业务规则、事务和异常处理。
3. **数据库（MySQL）**：负责任务数据的持久化存储。

前端与后端之间只通过 HTTP + JSON 通信；后端通过 Spring JDBC（`JdbcTemplate`）访问 MySQL，手写 SQL，便于理解数据库操作。

### 3.2 系统架构图

```mermaid
flowchart LR
    U["用户<br/>（桌面浏览器）"]
    FE["前端应用<br/>Vue 3 + Vite<br/>localhost:5173"]
    BE["后端应用<br/>Spring Boot<br/>localhost:8080"]
    DB[("MySQL 8.0<br/>数据库 taskflow<br/>表 tasks")]

    U -->|"鼠标/键盘操作"| FE
    FE -->|"HTTP + JSON<br/>Axios"| BE
    BE -->|"Spring JDBC<br/>JdbcTemplate + 参数化 SQL"| DB
    DB -->|"结果集"| BE
    BE -->|"JSON 响应"| FE
    FE -->|"页面更新"| U
```

> 端口号 `5173`、`8080` 为开发阶段默认值，属于待确认项（见第 13 节）。

### 3.3 部署形态

- 开发阶段：前端用 Vite 开发服务器（热更新），后端用 Spring Boot 内嵌 Tomcat，MySQL 作为本机服务，三者均运行在同一台 Windows 电脑上。
- 前端通过 Vite 代理把 `/api` 请求转发到 `http://localhost:8080`，从而在开发阶段避免跨域配置（待确认，备选方案是后端开启 CORS）。
- 第一版不做容器化、不做反向代理、不做多环境配置。

---

## 4. 前端、后端、数据库的职责划分

| 层次 | 负责 | 不负责 |
| --- | --- | --- |
| 前端 Vue | 页面布局与渲染；表单输入与即时校验（非空、长度）；调用接口；加载状态、错误提示；筛选切换；删除前确认 | 不直接访问数据库；不实现业务最终校验；不自造任务数据；不计算 `createdAt` / `updatedAt` |
| 后端 Spring Boot | 接收并解析 HTTP 请求；参数格式与业务规则校验；组织业务逻辑；调用 Repository；决定 HTTP 状态码；统一异常处理；返回 JSON | 不写页面代码；不拼接 HTML；不信任前端传来的状态和时间字段 |
| 数据库 MySQL | 存储任务记录；保证主键唯一、非空约束、默认值、`updated_at` 自动更新；执行查询与排序 | 不实现业务提示文案；不承担权限控制；不保存前端界面状态 |

**关键边界**：

- 前端传来的 `completed` 只在 FR-05 中被接受，创建任务时后端忽略该字段。
- `createdAt`、`updatedAt` 完全由服务端和数据库决定，前端只读。
- 业务规则（标题非空、长度 ≤ 200）在后端必须再校验一次，不能只依赖前端。

---

## 5. 前端目录结构

```text
frontend/
├── index.html                  # 页面入口 HTML
├── package.json                # 依赖与脚本（dev / build）
├── vite.config.js              # Vite 配置，包含 /api 代理
└── src/
    ├── main.js                 # 创建 Vue 应用并挂载
    ├── App.vue                 # 应用外壳，只负责卡片容器
    ├── api/
    │   └── taskApi.js          # 封装 Axios，集中定义 7 个任务接口
    ├── views/
    │   └── TaskListView.vue    # 任务列表页，组合表单、筛选、列表和详情
    ├── components/
    │   ├── TaskHeader.vue      # 标题与统计
    │   ├── TaskFilter.vue      # 全部 / 未完成 / 已完成切换
    │   ├── TaskList.vue        # 加载态 / 空态 / 列表容器
    │   ├── TaskForm.vue        # 输入标题并触发创建
    │   ├── TaskItem.vue        # 单条任务：勾选、编辑、删除、打开详情
    │   └── TaskDetail.vue      # 任务详情弹窗与备注编辑
    ├── composables/
    │   └── useTasks.js         # 列表状态、校验、增删改查
    ├── utils/
    │   └── format.js           # 时间格式化等纯函数
    └── style.css               # 全局基础样式
```

| 目录/文件 | 职责 |
| --- | --- |
| `api/taskApi.js` | 唯一的接口调用出口，页面组件不直接写 `axios.get`，便于统一修改路径和错误处理 |
| `views/` | 页面级组件，负责组合数据和子组件 |
| `components/` | 可复用的小组件，只通过 `props` 接收数据、通过事件向上通知 |
| `composables/` | 可复用的状态逻辑，当前 `useTasks` 管理列表、筛选和增删改查 |
| `utils/` | 与界面无关的纯函数，如把 `2026-10-28T10:15:30` 格式化为 `2026-10-28 10:15:30` |
| `style.css` | 全局样式，组件内部样式使用 `<style scoped>` |

> 第一版不引入 Vue Router 和 Pinia：只有一个主页面，页面用 `views/TaskListView.vue` 组织，状态集中在 `composables/useTasks.js`。

### 5.1 前端状态设计（最小化）

`useTasks.js` 中维护：

| 状态 | 类型 | 用途 |
| --- | --- | --- |
| `tasks` | 数组 | 当前列表数据 |
| `status` | 字符串 | `all` / `active` / `completed`，默认 `all` |
| `loading` | 布尔 | 是否正在请求 |
| `error` | 字符串 | 统一错误提示 |
| `editingId` | 数字或 `null` | 当前正在编辑标题的任务 |
| `savingId` | 数字或 `null` | 当前正在保存标题的任务 |
| `updatingId` | 数字或 `null` | 当前正在切换状态的任务 |
| `deletingId` | 数字或 `null` | 当前正在删除的任务 |

`TaskListView.vue` 额外维护详情弹窗状态：`detailTask`、`detailLoading`、`detailError`。

---

## 6. 后端包结构

基础包名：`io.github.bcning.taskflow`。

```text
TaskFlow/taskflow/
├── pom.xml
└── src/main/
    ├── java/io/github/bcning/taskflow/
    │   ├── TaskflowApplication.java           # 启动类
    │   ├── controller/
    │   │   └── TaskController.java            # 7 个 REST 接口
    │   ├── service/
    │   │   └── TaskService.java               # 业务规则与流程编排
    │   ├── repository/
    │   │   └── TaskRepository.java            # JdbcTemplate 与手写 SQL
    │   ├── entity/
    │   │   └── Task.java                      # 与 tasks 表对应的数据模型
    │   ├── dto/
    │   │   ├── TaskCreateRequest.java         # 创建请求体
    │   │   ├── TaskUpdateRequest.java         # 修改标题请求体
    │   │   ├── TaskStatusRequest.java         # 修改状态请求体
    │   │   └── TaskNoteRequest.java           # 修改备注请求体
    │   └── exception/
    │       ├── TaskNotFoundException.java     # 任务不存在
    │       ├── ErrorResponse.java             # 统一错误结构
    │       └── GlobalExceptionHandler.java    # 全局异常处理
    └── resources/
        ├── application.yml                    # 公共配置，不含密码
        └── application-local.yml.example      # 本地密码模板
```

> 响应直接使用 `Task` 实体，没有单独的 `TaskResponse` 类；请求使用 DTO 做参数校验。

| 包 | 职责 | 不该做的事 |
| --- | --- | --- |
| `controller` | 映射 URL，接收 `@PathVariable` / `@RequestBody` / `@RequestParam`，调用 Service，返回 `ResponseEntity` | 不写 SQL，不做复杂业务判断 |
| `service` | 校验业务规则（`trim`、长度）、判断任务是否存在、组织“先查后改”、决定返回对象 | 不直接处理 HTTP 细节 |
| `repository` | 用 `JdbcTemplate` 执行增删改查，把 `ResultSet` 映射为 `Task` | 不抛业务语义异常（由 Service 转换），不拼接 SQL |
| `entity` | `Task` 字段与 `tasks` 表一一对应 | 不加入与表无关的展示字段 |
| `dto` | 定义接口入参与出参结构，隔离数据库模型与接口契约 | 不写业务逻辑 |
| `exception` | 统一捕获并转换为标准错误响应 | 不吞掉异常不记录日志 |

**依赖方向**：`Controller → Service → Repository → JdbcTemplate → MySQL`，单向依赖，不允许反向调用。

### 6.1 关于 DTO 的取舍

当前实现采用“请求 DTO + Entity 响应”：

1. 创建请求不包含 `id` 和时间字段，用 DTO 可以明确接口契约；
2. 后续增加字段时，请求校验集中在 DTO；
3. 响应直接返回 `Task`，减少一层无实质差异的转换。

> 如果后续需要隐藏字段或组合多个实体，再增加响应 DTO。

---

## 7. 前后端请求与响应的基本流程

### 7.1 通用约定

| 项目 | 约定 |
| --- | --- |
| 基础路径 | 所有接口以 `/api` 开头 |
| 数据格式 | 请求体与响应体均为 JSON，`Content-Type: application/json; charset=UTF-8` |
| 字段命名 | JSON 使用小驼峰：`id`、`title`、`note`、`completed`、`createdAt`、`updatedAt` |
| 时间格式 | ISO-8601 本地时间，无时区后缀，例如 `2026-10-28T10:15:30` |
| 成功响应 | 直接返回任务对象或任务数组，不再额外包一层 `{ code, data }` |
| 失败响应 | 统一错误结构（见 7.3） |
| 认证 | 第一版无认证，不带 Token |
| 编码 | UTF-8，支持中文标题 |

> 不额外包 `{ code, data, message }` 的原因：HTTP 状态码已经能表达结果，再包一层会让前端判断重复，增加理解成本。这是一个明确的取舍。

### 7.2 统一响应示例

单个任务：

```json
{
  "id": 3,
  "title": "复习 MySQL 索引",
  "note": "",
  "completed": false,
  "createdAt": "2026-10-28T10:15:30",
  "updatedAt": "2026-10-28T10:15:30"
}
```

任务数组：

```json
[
  {
    "id": 3,
    "title": "复习 MySQL 索引",
    "note": "",
    "completed": false,
    "createdAt": "2026-10-28T10:15:30",
    "updatedAt": "2026-10-28T10:15:30"
  },
  {
    "id": 2,
    "title": "完成 TaskFlow 需求文档",
    "note": "补充验收记录",
    "completed": true,
    "createdAt": "2026-10-27T20:05:00",
    "updatedAt": "2026-10-28T09:00:00"
  }
]
```

### 7.3 统一错误结构

```json
{
  "timestamp": "2026-10-28T10:20:00",
  "status": 400,
  "error": "Bad Request",
  "message": "任务标题不能为空",
  "path": "/api/tasks"
}
```

| 字段 | 说明 |
| --- | --- |
| `timestamp` | 错误发生时间 |
| `status` | HTTP 状态码，与响应头一致 |
| `error` | 状态码对应的英文短语 |
| `message` | 面向用户的中文提示，可直接展示 |
| `path` | 出错的请求路径 |

### 7.4 一次完整请求的生命周期

以“加载任务列表”为例：

```mermaid
sequenceDiagram
    autonumber
    participant Page as TaskListView.vue
    participant Api as taskApi.js
    participant Ctrl as TaskController
    participant Svc as TaskService
    participant Repo as TaskRepository
    participant DB as MySQL

    Page->>Api: getTasks('all')
    Api->>Ctrl: GET /api/tasks?status=all
    Ctrl->>Svc: listTasks("all")
    Svc->>Repo: findAll()
    Repo->>DB: SELECT id, title, completed, created_at, updated_at FROM tasks ORDER BY created_at ASC, id ASC
    DB-->>Repo: ResultSet
    Repo-->>Svc: Task 对象
    Svc-->>Ctrl: Task 对象
    Ctrl-->>Api: 200 OK + JSON 数组
    Api-->>Page: 返回数组
    Page->>Page: 更新 tasks，渲染列表
```

---

## 8. 核心业务流程

### 8.1 创建任务（重点示例）

用户在 Vue 页面输入标题后，数据依次经过 Axios、Controller、Service、Repository，最终保存到 MySQL，再原路返回前端。

```mermaid
sequenceDiagram
    autonumber
    actor User as 用户
    participant Form as TaskForm.vue
    participant Page as TaskListView.vue
    participant Api as taskApi.js
    participant Ctrl as TaskController
    participant Svc as TaskService
    participant Repo as TaskRepository
    participant DB as MySQL

    User->>Form: 输入标题并点击“添加”
    Form->>Form: 前端校验：去空白后非空且长度 ≤ 200
    Form->>Page: emit('created', title)
    Page->>Api: createTask({ title })
    Api->>Ctrl: POST /api/tasks<br/>{"title": "复习 MySQL 索引"}
    Ctrl->>Ctrl: @Valid 校验请求体
    Ctrl->>Svc: createTask("复习 MySQL 索引")
    Svc->>Svc: trim 标题，再次校验业务规则
    Svc->>Repo: insert(title)
    Repo->>DB: INSERT INTO tasks (title, completed) VALUES (?, 0)
    DB-->>Repo: 自增主键 id = 3
    Repo-->>Svc: 3
    Svc->>Repo: findById(3)
    Repo->>DB: SELECT ... FROM tasks WHERE id = 3
    DB-->>Repo: 完整记录（含 created_at、updated_at）
    Repo-->>Svc: Task
    Svc-->>Ctrl: Task
    Ctrl-->>Api: 201 Created + Location: /api/tasks/3 + JSON
    Api-->>Page: 返回新任务对象
    Page->>Page: 将新任务追加到 tasks 数组末尾并清空输入框
    Page-->>User: 列表底部出现新任务
```

**逐步说明**：

1. **前端收集输入**：`TaskForm.vue` 的输入框绑定 `title`，点击按钮时先做前端校验，避免明显无效的请求。
2. **Axios 发请求**：`taskApi.js` 中调用 `axios.post('/api/tasks', { title })`，只提交标题，不提交 `completed` 和时间。
3. **Controller 接收**：`@PostMapping("/api/tasks")` 方法用 `@RequestBody @Valid TaskCreateRequest` 接收并校验；校验失败由全局异常处理返回 `400`。
4. **Service 处理业务**：对标题执行 `trim`，再次检查非空和长度；这一步不能省略，因为接口可能被直接调用（例如用 Postman）。
5. **Repository 执行 SQL**：使用 `JdbcTemplate.update` 执行参数化 `INSERT`，`completed` 写 `0`，时间字段交给数据库默认值；通过 `GeneratedKeyHolder` 取回自增 `id`。
6. **补查完整记录**：插入后按 `id` 再查一次，得到数据库生成的时间字段，避免在 Java 里自己造时间导致与数据库不一致。
7. **返回前端**：Controller 返回 `201`，响应体是完整任务对象；前端把返回值追加到列表末尾，不重新请求整个列表（也可以重新请求，第一版两种都可接受，倾向插入以减少请求）。
8. **失败路径**：任一步失败都不应留下半条数据；单条 `INSERT` 本身是原子的，Service 方法可加 `@Transactional` 作为习惯性保护。

### 8.2 查询任务列表与筛选

```mermaid
flowchart TD
    A["前端选择筛选条件"] --> B{"status 取值"}
    B -->|"all 或缺省"| C["GET /api/tasks"]
    B -->|"active"| D["GET /api/tasks?status=active"]
    B -->|"completed"| E["GET /api/tasks?status=completed"]
    C --> F["Controller 校验 status"]
    D --> F
    E --> F
    F -->|"合法"| G["Service 选择查询方法"]
    F -->|"非法"| H["返回 400 + 错误结构"]
    G --> I["Repository 执行参数化查询<br/>ORDER BY created_at ASC, id ASC"]
    I --> J["返回 200 + 数组"]
    J --> K["前端覆盖 tasks 并渲染"]
```

- `all`：`SELECT ... FROM tasks ORDER BY created_at ASC, id ASC`
- `active`：追加 `WHERE completed = 0`
- `completed`：追加 `WHERE completed = 1`
- 三种情况共用一个 `Task` 映射逻辑。

### 8.3 修改任务标题

1. 用户点击“编辑”，`TaskItem.vue` 进入编辑态，输入框预填当前标题。
2. 点击保存，前端校验后调用 `PUT /api/tasks/{id}`，请求体 `{ "title": "新标题" }`。
3. Controller 校验 `id` 与请求体；Service 先 `findById`，不存在抛 `TaskNotFoundException` → `404`。
4. Service `trim` 并校验长度，Repository 执行：

   ```sql
   UPDATE tasks
   SET title = ?, updated_at = CURRENT_TIMESTAMP
   WHERE id = ?
   ```

5. 返回更新后的任务对象（可复用刚查询的数据 + 新标题，或再次查询，建议再次查询保证时间准确）。
6. 前端用返回值替换列表中对应项，退出编辑态。

> 注意：MySQL 的 `ON UPDATE CURRENT_TIMESTAMP` 在“字段值未变化”时不会更新时间，且 JDBC 受影响行数可能为 0。因此 SQL 中显式写 `updated_at = CURRENT_TIMESTAMP`，避免“标题没变却返回 404/失败”的歧义。

### 8.4 修改任务完成状态

1. 用户勾选复选框，前端调用 `PATCH /api/tasks/{id}/status`，请求体 `{ "completed": true }`，请求期间禁用该行操作。
2. Service 校验任务存在，Repository 执行：

   ```sql
   UPDATE tasks
   SET completed = ?, updated_at = CURRENT_TIMESTAMP
   WHERE id = ?
   ```

3. 成功返回 `200` 和最新任务对象；前端用返回值更新列表中对应项。
4. 失败时前端把勾选状态恢复为原值，并提示错误。

> 当前采用“接口成功后再更新列表数据”的方式；复选框的浏览器原生勾选会立即变化，失败时再回滚。

### 8.5 删除任务

1. 用户点击删除，前端弹出确认框；取消则不请求。
2. 确认后调用 `DELETE /api/tasks/{id}`。
3. Service 先确认存在，不存在返回 `404`；存在则执行 `DELETE FROM tasks WHERE id = ?`。
4. 成功返回 `204`，无响应体；前端从数组中移除该项。
5. 数据库外键：第一版没有关联表，因此无需处理级联删除。

```mermaid
flowchart TD
    A["点击删除"] --> B{"确认删除？"}
    B -->|"取消"| C["结束，不发请求"]
    B -->|"确认"| D["DELETE /api/tasks/{id}"]
    D --> E{"任务是否存在"}
    E -->|"否"| F["404 + 错误结构"]
    E -->|"是"| G["DELETE FROM tasks WHERE id = ?"]
    G --> H["204 No Content"]
    H --> I["前端移除列表项"]
```

### 8.6 修改任务备注

1. 用户在详情弹窗中编辑备注文本，点击“保存备注”。
2. 前端调用 `PATCH /api/tasks/{id}/note`，请求体 `{ "note": "..." }`。
3. Service 先确认任务存在，执行 `trim` 并校验长度不超过 1000。
4. Repository 执行：

   ```sql
   UPDATE tasks
   SET note = ?, updated_at = CURRENT_TIMESTAMP
   WHERE id = ?
   ```

5. 成功返回 `200` 和完整任务对象；前端更新详情和列表中的对应项。
6. 备注为空是允许的，表示清空备注。

---

## 9. 接口设计

### 9.1 接口总表

| 编号 | 方法与路径 | 用途 | 成功响应 |
| --- | --- | --- | --- |
| API-01 | `GET /api/tasks` | 查询任务列表，`status` 可选 | `200` + 任务数组 |
| API-02 | `GET /api/tasks/{id}` | 查询单个任务 | `200` + 任务对象 |
| API-03 | `POST /api/tasks` | 创建任务，请求体 `{ "title": "..." }` | `201` + 任务对象 |
| API-04 | `PUT /api/tasks/{id}` | 修改标题，请求体 `{ "title": "..." }` | `200` + 任务对象 |
| API-05 | `PATCH /api/tasks/{id}/status` | 修改状态，请求体 `{ "completed": true }` | `200` + 任务对象 |
| API-06 | `DELETE /api/tasks/{id}` | 删除任务 | `204`，无响应体 |
| API-07 | `PATCH /api/tasks/{id}/note` | 修改备注，请求体 `{ "note": "..." }` | `200` + 任务对象 |

补充说明：

- `status` 取值为 `all`、`active`、`completed`，默认 `all`。
- 路径参数 `id` 必须为正整数。
- 每个接口的完整请求与响应示例见 9.2。

> 编号 API-01～API-07 与 `requirements.md` 中的 FR-01～FR-08 对应关系见 9.4。

### 9.2 接口详情

#### API-01 查询任务列表

```http
GET /api/tasks?status=active HTTP/1.1
```

- `status` 省略时按 `all` 处理。
- 非法取值（如 `status=done`）返回 `400`，`message` 为“status 只能是 all、active 或 completed”。
- 空结果返回 `200` 和 `[]`。

#### API-02 查询单个任务

```http
GET /api/tasks/3 HTTP/1.1
```

- 成功 `200` 返回任务对象。
- 不存在 `404`，`message` 为“任务不存在”。
- `id` 非正整数 `400`。

#### API-03 创建任务

```http
POST /api/tasks HTTP/1.1
Content-Type: application/json

{ "title": "复习 MySQL 索引" }
```

响应：

```http
HTTP/1.1 201 Created
Location: /api/tasks/3
Content-Type: application/json

{
  "id": 3,
  "title": "复习 MySQL 索引",
  "note": "",
  "completed": false,
  "createdAt": "2026-10-28T10:15:30",
  "updatedAt": "2026-10-28T10:15:30"
}
```

- 即使请求体带了 `completed` 或 `createdAt`，后端也忽略。
- 标题为空白或超长返回 `400`，`message` 指明具体原因。

#### API-04 修改任务标题

```http
PUT /api/tasks/3 HTTP/1.1
Content-Type: application/json

{ "title": "复习 MySQL 覆盖索引" }
```

- 成功 `200`，返回完整任务对象。
- 不存在 `404`；标题非法 `400`。
- 请求体缺少 `title` 返回 `400`。
- **设计说明**：从 REST 语义看，`PUT` 通常表示整体替换；本接口实际只更新 `title`。这样设计是因为需求只允许改标题，且能避免前端回传 `completed` 时误覆盖状态。若后续需要“一次提交多个字段”，再评估改为真正的整体更新或统一使用 `PATCH`（待确认）。

#### API-05 修改完成状态

```http
PATCH /api/tasks/3/status HTTP/1.1
Content-Type: application/json

{ "completed": true }
```

- 成功 `200`，返回完整任务对象。
- `completed` 缺失或为 `null` 返回 `400`。
- 重复提交相同值仍返回 `200`（幂等）。

#### API-06 删除任务

```http
DELETE /api/tasks/3 HTTP/1.1
```

- 成功 `204 No Content`，无响应体。
- 不存在 `404`。

#### API-07 修改备注

```http
PATCH /api/tasks/3/note HTTP/1.1
Content-Type: application/json

{ "note": "补充任务背景和注意事项" }
```

- 成功 `200`，返回完整任务对象。
- `note` 可以为空字符串，表示清空备注。
- 超过 1000 个字符返回 `400`。
- 任务不存在返回 `404`。

### 9.3 状态码约定

| 状态码 | 使用场景 | 是否带响应体 |
| --- | --- | --- |
| 200 OK | 查询成功、修改成功 | 是 |
| 201 Created | 创建成功 | 是 |
| 204 No Content | 删除成功 | 否 |
| 400 Bad Request | 参数缺失、格式错误、业务校验失败、非法 `status` | 是（错误结构） |
| 404 Not Found | 任务不存在、路径不存在 | 是（错误结构） |
| 405 Method Not Allowed | 路径存在但方法不支持 | 是（错误结构） |
| 415 Unsupported Media Type | 未使用 JSON 请求体 | 是（错误结构） |
| 500 Internal Server Error | 数据库异常、未预期异常 | 是（错误结构，信息脱敏） |

### 9.4 需求与接口对照

| 需求 | 接口 | 方法 |
| --- | --- | --- |
| FR-01 查询列表 | API-01 `/api/tasks` | GET |
| FR-02 创建任务 | API-03 `/api/tasks` | POST |
| FR-03 查询详情 | API-02 `/api/tasks/{id}` | GET |
| FR-04 修改标题 | API-04 `/api/tasks/{id}` | PUT |
| FR-05 修改状态 | API-05 `/api/tasks/{id}/status` | PATCH |
| FR-06 删除任务 | API-06 `/api/tasks/{id}` | DELETE |
| FR-07 状态筛选 | API-01 `/api/tasks?status=...` | GET |
| FR-08 修改备注 | API-07 `/api/tasks/{id}/note` | PATCH |

---

## 10. 异常处理原则

### 10.1 分层处理

| 层次 | 处理方式 |
| --- | --- |
| 前端 | 捕获 Axios 错误，读取 `error.response.data.message` 展示；网络错误统一提示“网络异常，请稍后重试”；按钮请求期间禁用，避免重复提交 |
| Controller | 只负责参数绑定和调用 Service，不写 `try-catch` 业务异常 |
| Service | 业务错误抛出自定义异常（如 `TaskNotFoundException`），参数问题抛出校验异常 |
| 全局异常处理 | `@RestControllerAdvice` 统一转换为 `ErrorResponse`，并记录日志 |
| Repository | 不吞异常，让 `DataAccessException` 上抛，由全局处理转为 `500` |
| 数据库 | 通过 `NOT NULL`、`CHECK`、主键约束兜底，防止脏数据 |

### 10.2 异常映射表

| 异常 | 状态码 | `message` 示例 |
| --- | --- | --- |
| `MethodArgumentNotValidException`（`@Valid` 失败） | 400 | 任务标题不能为空 |
| `MethodArgumentTypeMismatchException`（路径参数类型错误） | 400 | 任务 ID 必须为正整数 |
| `HttpMessageNotReadableException`（JSON 格式错误） | 400 | 请求参数格式错误 |
| 自定义 `InvalidStatusException` 或 `IllegalArgumentException` | 400 | status 只能是 all、active 或 completed |
| `TaskNotFoundException` | 404 | 任务不存在 |
| `NoHandlerFoundException` / `NoResourceFoundException` | 404 | 请求的接口不存在 |
| `HttpRequestMethodNotSupportedException` | 405 | 不支持的请求方法 |
| `HttpMediaTypeNotSupportedException` | 415 | 请求体必须为 JSON |
| `DataAccessException` | 500 | 数据访问失败，请稍后重试 |
| 其他 `Exception` | 500 | 服务器内部错误 |

### 10.3 原则

1. **不向前端返回堆栈和 SQL**：`message` 只给可读提示，详细异常写入后端日志。
2. **状态码与响应体一致**：`ErrorResponse.status` 必须等于实际 HTTP 状态码。
3. **一次只返回一条主要错误信息**：字段校验失败时取第一条，避免前端展示过长。
4. **日志分级**：`400` 记 `WARN`，`500` 记 `ERROR` 并带堆栈。
5. **不吞异常**：任何 `catch` 都必须记录日志或重新抛出。
6. **前端不依赖错误文案做逻辑判断**：只根据状态码决定行为，文案仅用于展示。

---

## 11. 开发顺序建议

按“先数据库、再后端、最后前端”的顺序推进，每一步都有可验证的成果。

| 阶段 | 内容 | 完成标志 |
| --- | --- | --- |
| 0 | 确认待定事项（MySQL 版本、包名、端口、代理方式） | 第 13 节问题有明确结论 |
| 1 | 执行 `database-design.md` 中的建库建表 SQL，插入示例数据 | 用命令行能 `SELECT` 出数据 |
| 2 | 创建 Spring Boot 工程，配置数据源，跑通启动 | 访问一个测试接口返回 `200` |
| 3 | 实现 Entity + Repository + Service + `GET /api/tasks` | 浏览器/Postman 能看到数据库中的任务 |
| 4 | 实现 `POST /api/tasks`，处理自增主键和时间 | 创建后数据库有记录 |
| 5 | 实现 `GET /{id}`、`PUT /{id}`、`PATCH /{id}/status`、`PATCH /{id}/note`、`DELETE /{id}` | 7 个接口均可用 |
| 6 | 加入参数校验与全局异常处理 | 各类错误返回预期状态码 |
| 7 | 创建 Vue 工程，实现列表加载和基础布局 | 页面能显示后端数据 |
| 8 | 实现创建、勾选、编辑、删除交互 | 页面可完成全部操作 |
| 9 | 实现状态筛选 | 三个筛选结果正确 |
| 10 | 联调与按验收脚本走查，修复问题 | `requirements.md` 第 9 节全部通过 |
| 11 | 补充 README 与启动说明（可选打包部署，待确认） | 他人可按文档启动 |

**建议习惯**：

- 每完成一个接口，先用 Postman 或 `curl` 验证，再接前端。
- 每完成一个功能提交一次 Git，提交信息写清功能编号，例如 `feat: 实现 FR-02 创建任务`。
- 遇到问题时先看后端日志，再看浏览器 Network 面板，最后看数据库数据。

---

## 12. 数据流与一致性要点（设计层面）

1. 前端所有数据来自接口，不使用本地假数据；页面刷新后重新请求。
2. 创建、修改、删除成功后，前端以接口返回值更新本地列表，保持“服务端为准”。
3. 列表排序由 SQL 保证，前端不再二次排序。
4. 时间字段统一由数据库生成，后端只做格式转换，避免前后端时间不一致。
5. 单条 SQL 操作天然原子；当前没有跨表操作，`@Transactional` 作为习惯保留在 Service 写操作方法上。
6. 删除与修改前先判断存在性，保证 `404` 语义准确。

---

## 13. 当前待确认的设计事项

| 编号 | 事项 | 备选方案 | 当前倾向 | 影响范围 |
| --- | --- | --- | --- | --- |
| D-01 | MySQL 版本与排序规则 | 8.0 + `utf8mb4_0900_ai_ci`；或 5.7 + `utf8mb4_general_ci` | 8.0 | 建表 SQL、`CHECK` 约束 |
| D-02 | 后端基础包名 | `com.example.taskflow` 或其他 | 已确定为 `io.github.bcning.taskflow` | 全部 Java 文件路径 |
| D-03 | 前端访问后端方式 | Vite 代理 `/api`；或后端配置 CORS | Vite 代理 | `vite.config.js`、是否写 CORS 配置 |
| D-04 | 端口 | 前端 5173、后端 8080 | 保持默认 | 代理配置、README |
| D-05 | 是否保留独立 DTO 层 | 保留请求 DTO；响应直接使用 Entity | 请求 DTO + Entity 响应 | 代码量、接口稳定性 |
| D-06 | 时间存储与时区 | 数据库 `DATETIME` 存本地时间；或 `TIMESTAMP` + UTC | `DATETIME`，统一 `Asia/Shanghai` | 时间显示、跨时区（当前无） |
| D-07 | 修改状态是否采用乐观更新 | 先改 UI 再请求；或等请求成功再改 | 接口成功后更新列表，失败回滚勾选 | 前端交互实现 |
| D-08 | 创建成功后是否重新拉取列表 | 插入返回值；或重新请求列表 | 插入返回值 | 请求次数、实现复杂度 |
| D-09 | 是否引入 Vue Router / Pinia | 第一版不引入；或提前引入 | 不引入 | 前端目录与状态管理 |
| D-10 | 前端是否使用 UI 组件库 | 原生 CSS；或 Element Plus | 待确认 | 依赖、学习成本、页面样式 |
| D-11 | 是否需要分页 | 不分页；或 `page`/`size` 参数 | 不分页 | 接口参数、SQL |
| D-12 | 部署方式 | 仅本地开发；或打包为 jar + 静态资源 | 仅本地 | 构建配置、README |

> 以上事项不影响接口路径和字段命名，但会影响具体实现方式。建议在阶段 0 一次性确认，避免写完后返工。
