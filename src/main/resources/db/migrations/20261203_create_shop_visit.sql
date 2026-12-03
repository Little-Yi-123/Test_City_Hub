CREATE TABLE IF NOT EXISTS tb_shop_visit(
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    shop_id BIGINT UNSIGNED NOT NULL COMMENT '商铺ID',
    visit_count INT UNSIGNED NOT NULL DEFAULT 1 COMMENT '访问次数',
    last_visit_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最近访问时间',
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '首次访问时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_shop (user_id,shop_id),
    KEY k_user_last_visit (user_id,last_visit_time)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_general_ci
    COMMENT='用户商铺浏览足迹';
