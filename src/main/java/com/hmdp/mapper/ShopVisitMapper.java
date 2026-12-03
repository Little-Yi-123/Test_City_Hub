package com.hmdp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hmdp.entity.ShopVisit;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

public interface ShopVisitMapper extends BaseMapper<ShopVisit> {
    @Insert("INSERT INTO tb_shop_visit(user_id, shop_id) " +
            "VALUES(#{userId}, #{shopId}) " +
            "ON DUPLICATE KEY UPDATE " +
            "visit_count = visit_count + 1, " +
            "last_visit_time = CURRENT_TIMESTAMP")
    int upsert(@Param("userId") Long userId, @Param("shopId") Long shopId);
}
