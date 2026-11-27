-- TaskFlow v1 数据库初始化脚本
-- 依据：docs/database-design.md 第 6 节、第 7 节、附录 A
-- 说明：本脚本只创建第一版需要的 tasks 表，不包含用户、分组等表。
-- 重复执行时，示例数据会被重复插入；如需重置，请先 TRUNCATE TABLE tasks。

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

-- 开发阶段示例数据（对应 database-design.md 第 7 节）
INSERT INTO tasks (title, completed, created_at, updated_at) VALUES
('学习 Spring Boot 基础',     0, '2026-10-26 09:00:00', '2026-10-26 09:00:00'),
('完成 TaskFlow 需求文档',    1, '2026-10-26 14:30:00', '2026-10-27 10:00:00'),
('整理本周学习笔记',          0, '2026-10-27 20:15:00', '2026-10-27 20:15:00'),
('复习 MySQL 索引',           1, '2026-10-28 08:45:00', '2026-10-28 09:10:00');
