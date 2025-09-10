-- 创建数据库
CREATE DATABASE IF NOT EXISTS exam_system
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE exam_system;

-- 创建学生成绩表
CREATE TABLE student_scores (
                                id INT PRIMARY KEY,
                                name VARCHAR(50) NOT NULL,
                                score DOUBLE NOT NULL,
                                exam_date TIMESTAMP NOT NULL
);