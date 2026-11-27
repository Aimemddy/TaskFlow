-- TaskFlow v1.1：为任务增加备注字段
-- 适用于已经执行过 v1_init.sql 的数据库。
USE taskflow;

ALTER TABLE tasks
    ADD COLUMN note VARCHAR(1000) NOT NULL DEFAULT '' COMMENT '任务备注，选填' AFTER title;
