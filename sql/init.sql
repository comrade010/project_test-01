CREATE DATABASE IF NOT EXISTS scenic_reservation
DEFAULT CHARACTER SET utf8mb4
DEFAULT COLLATE utf8mb4_general_ci;

USE scenic_reservation;

-- Spring Boot 启动后会自动创建表结构（ddl-auto=update）
-- 可在 application.yml 中修改数据库账号密码
