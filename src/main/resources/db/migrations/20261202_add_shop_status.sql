ALTER TABLE tb_shop
ADD COLUMN status TINYINT NOT NULL DEFAULT 1
    COMMENT '营业状态：1营业中，0休息中'
    AFTER open_hours;