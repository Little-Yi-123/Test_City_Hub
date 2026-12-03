package com.hmdp.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalTime;

@Data
@Accessors(chain = true)
@TableName("tb_shop_visit")
public class ShopVisit implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId("id")
    private Long id;

    private Long userId;

    private Long shopId;

    private Integer visitCount;

    private LocalTime lastVisitTime;

    private LocalTime createTime;
}
