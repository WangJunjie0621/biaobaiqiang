-- MySQL 建表脚本：与当前实体 User / Question / Answer 完全匹配

CREATE DATABASE IF NOT EXISTS zhihu_db
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE zhihu_db;

-- 用户表：users（对应 com.zhihu.entity.User）
DROP TABLE IF EXISTS users;
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  avatar VARCHAR(500),
  bio TEXT,
  email VARCHAR(100),
  nickname VARCHAR(50)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 问题表：questions（对应 com.zhihu.entity.Question）
DROP TABLE IF EXISTS questions;
CREATE TABLE questions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(255) NOT NULL,
  content TEXT,
  images TEXT,
  creator_id BIGINT NOT NULL,
  is_anonymous BOOLEAN NOT NULL DEFAULT FALSE,
  create_time DATETIME NOT NULL,
  INDEX idx_questions_creator_id (creator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 回答表：answers（对应 com.zhihu.entity.Answer）
DROP TABLE IF EXISTS answers;
CREATE TABLE answers (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  content TEXT NOT NULL,
  images TEXT,
  question_id BIGINT NOT NULL,
  creator_id BIGINT NOT NULL,
  is_anonymous BOOLEAN NOT NULL DEFAULT FALSE,
  like_count INT NOT NULL DEFAULT 0,
  create_time DATETIME NOT NULL,
  INDEX idx_answers_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 点赞记录表：like_records（对应 com.zhihu.entity.LikeRecord）
DROP TABLE IF EXISTS like_records;
CREATE TABLE like_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  answer_id BIGINT NOT NULL,
  UNIQUE KEY uk_user_answer (user_id, answer_id),
  INDEX idx_like_records_answer_id (answer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


