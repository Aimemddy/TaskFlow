# TaskFlow 个人任务管理系统 — 数据库设计说明书

## 1. 文档信息

| 项目 | 内容 |
| --- | --- |
| 项目名称 | TaskFlow 个人任务管理系统 |
| 文档名称 | 数据库设计说明书 |
| 文档版本 | v0.1（第一版草案） |
| 编写日期 | 2026-10-28 |
| 关联文档 | `requirements.md`、`system-design.md` |
| 数据库 | MySQL（版本待确认，暂按 8.0 编写） |
| 设计范围 | 第一版 `tasks` 单表 |

---

## 2. 数据库设计目标

1. **够用**：第一版只有任务一种业务对象，只设计一张 `tasks` 表，不提前建 `users` 表、不建关联表。
2. **正确**：主键唯一、标题非空、状态只能是 0/1、时间自动维护，避免脏数据。
3. **可持久化**：数据写入磁盘，重启后端或数据库服务后仍能查询。
4. **易理解**：字段少、命名直白、类型常规，初学者能看懂每条 SQL。
5. **可演进**：后续增加“任务描述”“截止日期”等字段时，可在原表上扩展，不需要推翻设计。
6. **与后端一致**：数据库约束与后端校验规则一一对应，不出现“前端允许、数据库拒绝”的规则冲突。

### 2.1 设计取舍

| 取舍 | 决定 | 原因 |
| --- | --- | --- |
| 是否建用户表 | 不建 | 第一版无登录，单用户自用；建表后无数据可关联，属于过度设计 |
| 是否软删除 | 不做，物理删除 | 减少 `deleted` 字段和所有查询条件，降低理解成本 |
| 是否使用外键 | 不使用 | 只有一张表，没有关联对象，外键无实际作用 |
| 是否使用 ORM | 不使用，用 Spring JDBC | 手写 SQL 便于理解表结构和数据库操作 |
| 时间字段类型 | `DATETIME` | 不受 `TIMESTAMP` 2038 年上限影响，语义直观 |
| 状态字段类型 | `TINYINT(1)` | MySQL 中 `BOOLEAN` 本身就是 `TINYINT(1)` 的别名，写 `TINYINT(1)` 更明确 |
| 是否加 `CHECK` 约束 | 加，作为兜底 | 数据库层也拦住空标题，但主校验仍在后端 |
| 是否加唯一索引 | 不加 | 需求允许标题重复（BR-04） |

---

## 3. 数据库命名建议

| 对象 | 规则 | 示例 |
| --- | --- | --- |
| 数据库名 | 小写英文，单词间用下划线，与项目同名 | `taskflow` |
| 表名 | 小写英文复数名词 | `tasks` |
| 字段名 | 小写下划线（snake_case） | `created_at`、`updated_at` |
| 主键 | 统一命名 `id` | `id` |
| 索引 | `idx_表名_字段名` | `idx_tasks_completed` |
| 唯一索引 | `uk_表名_字段名` | 本版无 |
| 约束 | `chk_表名_含义` | `chk_tasks_title_not_blank` |
| 字符集 | 统一 `utf8mb4`，支持中文与 emoji | `utf8mb4` |
| 排序规则 | 统一使用数据库默认，暂定 `utf8mb4_0900_ai_ci` | 待确认 |
| 存储引擎 | 统一 `InnoDB` | 支持事务、行级锁 |

**大小写说明**：Windows 下 MySQL 默认表名不区分大小写，Linux 下默认区分。为避免以后迁移出问题，所有 SQL 中表名和字段名统一使用小写。

---

## 4. 核心数据表设计

### 4.1 表清单

| 表名 | 中文名 | 说明 | 预估数据量 |
| --- | --- | --- | --- |
| `tasks` | 任务表 | 保存全部个人任务，第一版唯一的业务表 | 个人使用，百条以内 |

### 4.2 `tasks` 表结构

| 字段 | 数据类型 | 约束与默认值 | 含义 |
| --- | --- | --- | --- |
| `id` | `BIGINT UNSIGNED` | 主键，`AUTO_INCREMENT`，非空 | 任务唯一标识 |
| `title` | `VARCHAR(200)` | 非空，无默认值，长度 1～200 字符 | 任务标题 |
| `note` | `VARCHAR(1000)` | 非空，默认空字符串，长度 0～1000 字符 | 任务备注，选填 |
| `completed` | `TINYINT(1)` | 非空，默认 `0`，取值只能是 `0` 或 `1` | 完成状态：`0` 未完成，`1` 已完成 |
| `created_at` | `DATETIME` | 非空，默认 `CURRENT_TIMESTAMP`，创建后不再修改 | 创建时间 |
| `updated_at` | `DATETIME` | 非空，默认 `CURRENT_TIMESTAMP`，修改时刷新 | 最后修改时间 |

### 4.3 字段与 Java / JSON 的对应关系

| 数据库字段 | MySQL 类型 | Java / JSON | 说明 |
| --- | --- | --- | --- |
| `id` | `BIGINT UNSIGNED` | `Long` / `id` | `BIGINT UNSIGNED` 最大值理论上超出 `Long` 范围，但自增远达不到，实际安全 |
| `title` | `VARCHAR(200)` | `String` / `title` | 保存 `trim` 后的值 |
| `note` | `VARCHAR(1000)` | `String` / `note` | 选填，保存 `trim` 后的值，默认空字符串 |
| `completed` | `TINYINT(1)` | `boolean` / `completed` | JDBC 用 `getBoolean` 读取，`0 → false`，`1 → true` |
| `created_at` | `DATETIME` | `LocalDateTime` / `createdAt` | 只读，由数据库写入 |
| `updated_at` | `DATETIME` | `LocalDateTime` / `updatedAt` | 只读，由数据库写入 |

> 三份文档中的字段命名以此表为准：数据库用下划线，Java 实体用驼峰，JSON 用驼峰。映射在 `TaskRepository` 的 `RowMapper` 中完成。

### 4.4 字段设计说明

**`id`**

- 使用自增整数，简单、有序、便于排查问题。
- 不使用 UUID：字符串主键在手动测试和阅读数据时不直观，且占用空间更大。
- 前端不能指定 `id`，插入时由数据库生成。

**`title`**

- `VARCHAR(200)` 在 MySQL 中按**字符**计数（不是字节），中文标题也按字符计算，与需求“200 个字符”一致。
- 不设默认值，因为空标题没有业务意义；由 `NOT NULL` + `CHECK` 双重保证。
- 保存前由后端 `trim`，避免出现首尾空格导致的“看起来一样却不等”的问题。

**`note`**

- 用来补充任务背景、验收标准或注意事项，属于选填字段。
- `VARCHAR(1000)`，默认空字符串，避免列表和详情出现 `null` 判断。
- 后端保存前执行 `trim`，并校验长度不超过 1000。
- 列表接口和详情接口都会返回该字段，详情弹窗负责展示和编辑。

**`completed`**

- 用 `TINYINT(1)` 而不是字符串或枚举：只有两种状态，用数字最省空间且查询高效。
- 默认 `0`，保证新建任务一定是未完成，即使后端漏传该字段也不会报错。
- 使用 `CHECK (completed IN (0, 1))` 限制取值，防止手工执行 SQL 时写入 `2`。

**`created_at` / `updated_at`**

- 使用 `DATETIME` 而不是 `TIMESTAMP`：`DATETIME` 范围到 9999 年，不受 2038 问题影响；且不随时区自动转换，行为更好理解。
- `DEFAULT CURRENT_TIMESTAMP`：插入时不传时间也能自动记录。
- `ON UPDATE CURRENT_TIMESTAMP`：更新行时自动刷新 `updated_at`，作为数据库层的兜底。
- **注意**：MySQL 在“新值与旧值完全相同”时不会触发 `ON UPDATE`，此时受影响行数可能为 0。因此后端 `UPDATE` 语句中显式写 `updated_at = CURRENT_TIMESTAMP`，不单纯依赖该特性（详见第 8 节）。
- 时间精度默认到秒。第一版不需要毫秒；如果后续需要，可改为 `DATETIME(3)`（待确认）。

---

## 5. 主键、索引及约束设计

### 5.1 主键

| 名称 | 字段 | 类型 | 说明 |
| --- | --- | --- | --- |
| `PRIMARY` | `id` | `BIGINT UNSIGNED` | 聚簇索引，自增，唯一标识一条任务 |

- 自增主键插入性能好，且新记录集中在索引末尾。
- 主键不允许更新，也不允许复用已删除的 ID。

### 5.2 索引

| 索引名 | 字段 | 类型 | 用途 |
| --- | --- | --- | --- |
| `PRIMARY` | `id` | 主键 | 按 ID 查询、更新、删除（FR-03～FR-06） |
| `idx_tasks_completed` | `completed` | 普通索引 | 按完成状态筛选（FR-07） |
| `idx_tasks_created_at` | `created_at` | 普通索引 | 列表按创建时间排序（FR-01） |

**是否需要这些索引？**

- 数据量在千条以内时，全表扫描也很快，索引并非必需。
- 保留索引的目的是让建表语句贴近真实项目写法，并观察 `EXPLAIN` 的效果，属于学习价值大于性能价值。
- 不为 `title` 建索引：第一版没有按标题搜索的功能，且标题允许重复。

### 5.3 约束

| 约束名 | 类型 | 内容 | 作用 |
| --- | --- | --- | --- |
| `PRIMARY` | 主键 | `id` | 保证唯一 |
| `NOT NULL` | 非空 | `id`、`title`、`completed`、`created_at`、`updated_at` | 防止关键字段缺失 |
| `DEFAULT` | 默认值 | `completed = 0`、时间为 `CURRENT_TIMESTAMP` | 简化插入语句 |
| `chk_tasks_title_not_blank` | `CHECK` | `CHAR_LENGTH(TRIM(title)) BETWEEN 1 AND 200` | 兜底拦截空白或超长标题 |
| `chk_tasks_completed_value` | `CHECK` | `completed IN (0, 1)` | 保证状态取值合法 |

> `CHECK` 约束在 MySQL 8.0.16 及以上版本才真正生效；5.7 会解析但忽略。若实际环境是 5.7，需要依靠后端校验保证规则（见第 9 节 Q-01）。

### 5.4 数据库校验与后端校验的对应关系

| 规则编号 | 规则 | 后端校验 | 数据库约束 |
| --- | --- | --- | --- |
| BR-01 | 标题不能为空 | `@NotBlank` + Service `trim` 后判空 | `NOT NULL` + `CHECK` |
| BR-02 | 标题 ≤ 200 字符 | `@Size(max = 200)` + Service 复查 | `VARCHAR(200)` + `CHECK` |
| BR-03 | 标题去空白 | Service `trim()` | 无（由后端保证写入值） |
| BR-03N | 备注长度 ≤ 1000 | `@Size(max = 1000)` + Service 复查 | `VARCHAR(1000)` |
| BR-05 | 新任务默认未完成 | 忽略请求中的 `completed`，固定 `false` | `DEFAULT 0` |
| BR-07 | 修改时更新 `updated_at` | `UPDATE` 中显式赋值 | `ON UPDATE CURRENT_TIMESTAMP` |
| BR-11 | 状态只有两种取值 | Java `boolean` 类型保证 | `CHECK (completed IN (0, 1))` |

**原则**：后端校验是“主校验”，负责给出友好提示；数据库约束是“最后防线”，负责保证数据本身正确。两者规则必须一致，不允许数据库比后端更严格（否则用户会收到 500 而不是 400）。

---

## 6. 数据库建表 SQL

以下 SQL 可在 MySQL 8.0 客户端（命令行、Workbench、DataGrip 等）中直接执行。

```sql
-- 1. 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS taskflow
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE taskflow;

-- 2. 创建任务表
CREATE TABLE IF NOT EXISTS tasks (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '任务 ID，自增主键',
    title       VARCHAR(200)    NOT NULL                COMMENT '任务标题，1~200 个字符',
    note        VARCHAR(1000)   NOT NULL DEFAULT ''      COMMENT '任务备注，选填',
    completed   TINYINT(1)      NOT NULL DEFAULT 0      COMMENT '完成状态：0 未完成，1 已完成',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    PRIMARY KEY (id),
    KEY idx_tasks_completed (completed),
    KEY idx_tasks_created_at (created_at),
    CONSTRAINT chk_tasks_title_not_blank CHECK (CHAR_LENGTH(TRIM(title)) BETWEEN 1 AND 200),
    CONSTRAINT chk_tasks_completed_value CHECK (completed IN (0, 1))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '个人任务表';
```

### 6.1 执行后的验证

```sql
-- 查看表结构
DESC tasks;

-- 查看建表语句（确认字符集、约束、默认值）
SHOW CREATE TABLE tasks;

-- 查看索引
SHOW INDEX FROM tasks;
```

预期：

- `id` 为 `PRI`，`Extra` 为 `auto_increment`。
- `note` 默认值为空字符串，长度上限 1000。
- `completed` 默认值为 `0`。
- `created_at`、`updated_at` 默认值为 `CURRENT_TIMESTAMP`。
- 存在 `idx_tasks_completed`、`idx_tasks_created_at` 两个索引。

### 6.2 关于排序规则的说明

- `utf8mb4_0900_ai_ci` 是 MySQL 8.0 的默认排序规则，`ai` 表示不区分重音，`ci` 表示不区分大小写。
- 如果本机 MySQL 版本低于 8.0，需要把 `utf8mb4_0900_ai_ci` 改为 `utf8mb4_general_ci`，否则建库会报错。
- 第一版不按标题搜索，所以排序规则对功能没有实质影响，保持与数据库默认一致即可。

---

## 7. 示例数据 SQL

用于开发联调和验收测试，包含未完成和已完成两种状态。

```sql
USE taskflow;

-- 清空旧数据（仅用于本地开发，谨慎执行）
-- TRUNCATE TABLE tasks;

INSERT INTO tasks (title, completed, created_at, updated_at) VALUES
('学习 Spring Boot 基础',     0, '2026-10-26 09:00:00', '2026-10-26 09:00:00'),
('完成 TaskFlow 需求文档',    1, '2026-10-26 14:30:00', '2026-10-27 10:00:00'),
('整理本周学习笔记',          0, '2026-10-27 20:15:00', '2026-10-27 20:15:00'),
('复习 MySQL 索引',           1, '2026-10-28 08:45:00', '2026-10-28 09:10:00');
```

> 也可以省略时间字段，让数据库自动填充：
>
> ```sql
> INSERT INTO tasks (title) VALUES ('临时任务');
> ```
>
> 示例数据显式写入时间，是为了让列表排序和筛选结果在每次初始化后保持一致，方便验收。

### 7.1 验证查询

```sql
-- 查询全部，按列表接口的排序规则
SELECT id, title, completed, created_at, updated_at
FROM tasks
ORDER BY created_at ASC, id ASC;

-- 模拟 status=active（未完成）
SELECT id, title FROM tasks WHERE completed = 0 ORDER BY created_at ASC, id ASC;

-- 模拟 status=completed（已完成）
SELECT id, title FROM tasks WHERE completed = 1 ORDER BY created_at ASC, id ASC;

-- 统计数量
SELECT completed, COUNT(*) AS total FROM tasks GROUP BY completed;
```

预期结果：共 4 条，未完成 2 条（`学习 Spring Boot 基础`、`整理本周学习笔记`），已完成 2 条（`完成 TaskFlow 需求文档`、`复习 MySQL 索引`）。

### 7.2 重置测试数据

```sql
TRUNCATE TABLE tasks;
```

`TRUNCATE` 会清空数据并把自增计数器重置为 1。开发阶段可重复执行建表与示例数据脚本，快速回到初始状态。

---

## 8. 数据持久化与数据一致性注意事项

### 8.1 持久化

1. **存储引擎必须为 InnoDB**：支持事务和崩溃恢复；MySQL 8.0 默认即 InnoDB。
2. **数据文件位置**：由 MySQL 的 `datadir` 决定，不在项目目录内。备份数据库不能只复制项目文件夹。
3. **重启验证**：停止 Spring Boot 再启动，任务仍能查询；停止 MySQL 服务再启动，数据仍存在。
4. **字符集统一**：数据库、表、连接三处都使用 `utf8mb4`，避免中文乱码。JDBC URL 建议携带 `characterEncoding=utf8`（Connector/J 8 会映射到 `utf8mb4`）。

### 8.2 连接配置建议

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/taskflow?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true
    username: taskflow_user
    password: 待确认（本地配置文件填写，不提交到公开仓库）
    driver-class-name: com.mysql.cj.jdbc.Driver
```

> 时区参数写法与 Connector/J 版本有关：8.0.23 之后推荐 `connectionTimeZone=Asia/Shanghai`，旧版本使用 `serverTimezone`。第一版保持简单，具体写法在联调时确认（Q-02）。

#### 8.2.1 创建应用账号

`taskflow_user` 不会随建库脚本自动创建，首次连接前需要手动执行一次（把密码换成自己的本地密码）：

```sql
CREATE USER IF NOT EXISTS 'taskflow_user'@'localhost'
    IDENTIFIED BY '你的本地密码';

GRANT SELECT, INSERT, UPDATE, DELETE ON taskflow.* TO 'taskflow_user'@'localhost';

FLUSH PRIVILEGES;
```

验证账号可用：

```sql
mysql -u taskflow_user -p -e "USE taskflow; SHOW TABLES; SELECT COUNT(*) FROM tasks;"
```

创建账号后，把同一个密码填入 `application.yml` 的 `spring.datasource.password`。

> 本地开发临时用 `root` 也能连通，但不要把 `root` 账号写进正式配置；应用账号只授予 `taskflow` 库的增删改查权限即可。

### 8.3 一致性注意事项

| 编号 | 事项 | 说明与做法 |
| --- | --- | --- |
| DC-01 | 时间以数据库为准 | 插入不传时间，使用默认值；修改时用 `CURRENT_TIMESTAMP`，不在 Java 中 `new Date()` |
| DC-02 | `updated_at` 显式更新 | `UPDATE tasks SET ..., updated_at = CURRENT_TIMESTAMP WHERE id = ?`；不依赖 `ON UPDATE` 的“值不变不更新”行为 |
| DC-03 | 标题写入前 `trim` | 数据库的 `CHECK (CHAR_LENGTH(TRIM(title)) ...)` 是兜底，实际存储值必须是 `trim` 后的结果 |
| DC-04 | 先判断存在再修改/删除 | 保证 `404` 语义准确，也避免“更新 0 行”被误判为成功 |
| DC-05 | 单条语句即可保证原子性 | 当前所有操作只涉及一张表、一条语句；Service 写方法仍建议加 `@Transactional`，为后续扩展做准备 |
| DC-06 | 使用参数化 SQL | `jdbcTemplate.update("UPDATE tasks SET title = ? WHERE id = ?", title, id)`，禁止拼接 |
| DC-07 | 自增 ID 不保证连续 | 删除或回滚会留下空洞，属于正常现象，业务不得依赖 ID 连续 |
| DC-08 | 删除是物理删除 | 删除后无法恢复；如需保留历史，需改软删除并同步修改所有查询（本版不做） |
| DC-09 | 不做跨表事务 | 第一版无关联表，不存在跨表一致性问题 |
| DC-10 | 数据库账号最小权限 | 应用账号只需 `taskflow` 库的 `SELECT/INSERT/UPDATE/DELETE`，不授予 `DROP` 等权限（建议） |

### 8.4 常见数据问题与排查

| 现象 | 可能原因 | 排查方式 |
| --- | --- | --- |
| 中文变成 `???` | 连接或表字符集不是 `utf8mb4` | `SHOW CREATE TABLE tasks;` 检查，JDBC URL 增加 `characterEncoding=utf8` |
| 插入报 `Incorrect string value` | 字段字符集为 `utf8`，存不下 emoji | 改为 `utf8mb4` |
| `updated_at` 没变化 | 新值与旧值相同，或 SQL 未显式赋值 | 检查 `UPDATE` 语句是否写了 `updated_at = CURRENT_TIMESTAMP` |
| 创建时间比实际时间差 8 小时 | 时区配置不一致 | 统一 `Asia/Shanghai`，检查 JDBC 参数和 MySQL `time_zone` |
| 删除/更新返回成功但没生效 | 未判断受影响行数，或 `WHERE` 条件写错 | 检查 `id` 与 `update` 返回值 |

---

## 9. 当前待确认的问题

| 编号 | 问题 | 当前假设 | 影响 |
| --- | --- | --- | --- |
| Q-01 | MySQL 实际版本 | 8.0+，支持 `CHECK` 和 `utf8mb4_0900_ai_ci` | 低于 8.0.16 时 `CHECK` 不生效；低于 8.0 时排序规则需替换 |
| Q-02 | 时区与 JDBC 时间参数 | 服务器、MySQL、JDBC 统一 `Asia/Shanghai` | 时间显示是否偏移 8 小时 |
| Q-03 | 数据库名、用户名、密码 | 库名 `taskflow`；应用账号待建；密码本地配置 | 建库脚本与 `application.yml` |
| Q-04 | 是否需要毫秒级时间精度 | 第一版精确到秒 | 若需要改为 `DATETIME(3)`，接口格式也要带毫秒 |
| Q-05 | 是否需要软删除字段 `deleted` | 不需要 | 若需要，所有查询需加 `deleted = 0`，接口删除逻辑改为更新 |
| Q-06 | 是否需要扩展字段（备注、截止日期、优先级） | 备注 `note` 已增加；截止日期、优先级等仍不需要 | 影响表结构、Entity、DTO 和页面 |
| Q-07 | 标题长度按字符还是字节 | 按字符，`VARCHAR(200)` | 中文场景下按字符更符合直觉，emoji 计数需实测 |
| Q-08 | 是否保留 `CHECK` 约束 | 保留，作为兜底 | 某些云数据库或旧版本可能不支持，需要时可删除 |
| Q-09 | 是否需要初始化脚本自动化 | 第一版手工执行 SQL | 后续可用 Flyway 等工具管理（本版不引入） |
| Q-10 | 数据备份方式 | 第一版不设计 | 后续可用 `mysqldump` 定期备份 |

> 建议在开始编码前确认 Q-01、Q-02、Q-03，其余可在开发过程中逐步决定。

---

## 附录 A：完整初始化脚本（可一次性执行）

```sql
CREATE DATABASE IF NOT EXISTS taskflow
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE taskflow;

CREATE TABLE IF NOT EXISTS tasks (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '任务 ID，自增主键',
    title       VARCHAR(200)    NOT NULL                COMMENT '任务标题，1~200 个字符',
    note        VARCHAR(1000)   NOT NULL DEFAULT ''      COMMENT '任务备注，选填',
    completed   TINYINT(1)      NOT NULL DEFAULT 0      COMMENT '完成状态：0 未完成，1 已完成',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    PRIMARY KEY (id),
    KEY idx_tasks_completed (completed),
    KEY idx_tasks_created_at (created_at),
    CONSTRAINT chk_tasks_title_not_blank CHECK (CHAR_LENGTH(TRIM(title)) BETWEEN 1 AND 200),
    CONSTRAINT chk_tasks_completed_value CHECK (completed IN (0, 1))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '个人任务表';

INSERT INTO tasks (title, completed, created_at, updated_at) VALUES
('学习 Spring Boot 基础',     0, '2026-10-26 09:00:00', '2026-10-26 09:00:00'),
('完成 TaskFlow 需求文档',    1, '2026-10-26 14:30:00', '2026-10-27 10:00:00'),
('整理本周学习笔记',          0, '2026-10-27 20:15:00', '2026-10-27 20:15:00'),
('复习 MySQL 索引',           1, '2026-10-28 08:45:00', '2026-10-28 09:10:00');
```

## 附录 B：字段与需求/接口对照

| 字段 | 需求规则 | 接口中出现位置 |
| --- | --- | --- |
| `id` | BR-08 | 所有接口的路径参数或响应字段 |
| `title` | BR-01、BR-02、BR-03、BR-04 | POST / PUT 请求体；全部响应 |
| `note` | FR-08 | PATCH /note 请求体；全部响应 |
| `completed` | BR-05、BR-11 | PATCH 请求体；全部响应 |
| `created_at` | BR-06 | 全部响应（`createdAt`） |
| `updated_at` | BR-07 | 全部响应（`updatedAt`） |
