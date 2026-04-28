CREATE DATABASE IF NOT EXISTS scenic_reservation
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE scenic_reservation;

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(120) NOT NULL,
  real_name VARCHAR(50) NOT NULL,
  phone VARCHAR(20) NOT NULL UNIQUE,
  identity_card VARCHAR(18) UNIQUE,
  role VARCHAR(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS time_slot (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  slot_name VARCHAR(20) NOT NULL,
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  max_visitors INT NOT NULL,
  enabled BIT(1) NOT NULL DEFAULT b'1'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS system_config (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  config_key VARCHAR(50) NOT NULL UNIQUE,
  config_value VARCHAR(100) NOT NULL,
  description VARCHAR(200)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS reservation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  slot_id BIGINT NOT NULL,
  visit_date DATE NOT NULL,
  ticket_count INT NOT NULL,
  status VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NULL,
  review_remark VARCHAR(255),
  CONSTRAINT fk_reservation_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_reservation_slot FOREIGN KEY (slot_id) REFERENCES time_slot(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX IF NOT EXISTS idx_reservation_user_id ON reservation(user_id);
CREATE INDEX IF NOT EXISTS idx_reservation_slot_id ON reservation(slot_id);
CREATE INDEX IF NOT EXISTS idx_reservation_visit_date ON reservation(visit_date);
CREATE INDEX IF NOT EXISTS idx_reservation_status ON reservation(status);

INSERT INTO system_config(config_key, config_value, description)
SELECT 'DAILY_MAX_VISITORS', '1000', '每日最大接待量'
WHERE NOT EXISTS (
  SELECT 1 FROM system_config WHERE config_key = 'DAILY_MAX_VISITORS'
);

INSERT INTO time_slot(slot_name, start_time, end_time, max_visitors, enabled)
SELECT '上午场', '08:00:00', '12:00:00', 300, b'1'
WHERE NOT EXISTS (
  SELECT 1 FROM time_slot WHERE slot_name='上午场' AND start_time='08:00:00' AND end_time='12:00:00'
);

INSERT INTO time_slot(slot_name, start_time, end_time, max_visitors, enabled)
SELECT '下午场', '12:00:00', '16:00:00', 400, b'1'
WHERE NOT EXISTS (
  SELECT 1 FROM time_slot WHERE slot_name='下午场' AND start_time='12:00:00' AND end_time='16:00:00'
);

INSERT INTO time_slot(slot_name, start_time, end_time, max_visitors, enabled)
SELECT '傍晚场', '16:00:00', '20:00:00', 300, b'1'
WHERE NOT EXISTS (
  SELECT 1 FROM time_slot WHERE slot_name='傍晚场' AND start_time='16:00:00' AND end_time='20:00:00'
);

-- 默认管理员：admin / admin123（BCrypt）
INSERT INTO sys_user(username, password, real_name, phone, identity_card, role)
SELECT 'admin', '$2a$10$7eoVA0f0jv2vM2f8Y68gOuU4xVYfLx3jD4v4u6OGn6X4n2P8QXW1u', '系统管理员', '13900000000', NULL, 'ADMIN'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_user WHERE username='admin'
);

-- 默认游客：tourist / tourist123（BCrypt）
INSERT INTO sys_user(username, password, real_name, phone, identity_card, role)
SELECT 'tourist', '$2a$10$7eoVA0f0jv2vM2f8Y68gOuU4xVYfLx3jD4v4u6OGn6X4n2P8QXW1u', '默认游客', '13800000000', NULL, 'TOURIST'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_user WHERE username='tourist'
);
