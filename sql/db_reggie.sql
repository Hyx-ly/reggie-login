CREATE DATABASE IF NOT EXISTS reggie DEFAULT CHARACTER SET utf8mb4;
USE reggie;

DROP TABLE IF EXISTS employee;
CREATE TABLE employee (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  name        VARCHAR(32)  NOT NULL COMMENT '姓名',
  username    VARCHAR(32)  NOT NULL COMMENT '登录名',
  password    VARCHAR(64)  NOT NULL COMMENT '口令摘要',
  phone       VARCHAR(11)           COMMENT '手机号',
  status      INT          NOT NULL DEFAULT 1 COMMENT '1 启用 0 停用',
  fail_count  INT          NOT NULL DEFAULT 0 COMMENT '连续失败次数',
  lock_until  DATETIME              COMMENT '锁定截止时间',
  PRIMARY KEY (id),
  UNIQUE KEY idx_username (username)
) COMMENT '员工';

INSERT INTO employee (name, username, password, phone) VALUES
  ('管理员', 'admin', 'e10adc3949ba59abbe56e057f20f883e', '13800000000');
