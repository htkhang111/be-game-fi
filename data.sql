DROP DATABASE IF EXISTS Game_EchoMMO;
CREATE DATABASE Game_EchoMMO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE Game_EchoMMO;

-- Tạo bảng Player
CREATE TABLE player
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(255),
    hp         INT DEFAULT 100,
    max_hp     INT DEFAULT 100,
    energy     INT DEFAULT 50,
    max_energy INT DEFAULT 50,
    atk        INT DEFAULT 10,
    def        INT DEFAULT 5,
    spd        INT DEFAULT 10,
    lv         INT DEFAULT 1,
    exp        INT DEFAULT 0,
    gold       INT DEFAULT 100
);

-- Tạo bảng Inventory (liên kết với Player)
CREATE TABLE inventory_item
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    player_id  BIGINT,
    item_name  VARCHAR(255),
    type       VARCHAR(50), -- 'consumable' hoặc 'equipment'
    quantity   INT DEFAULT 1,
    stats_json TEXT,        -- Lưu chỉ số phụ (vd: {"atk": 5}) dưới dạng JSON cho nhanh
    FOREIGN KEY (player_id) REFERENCES player (id)
);

-- Insert dữ liệu mẫu
INSERT INTO player (name, hp, max_hp, atk, gold)
VALUES ('Samurai', 500, 500, 45, 100);