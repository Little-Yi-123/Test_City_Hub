package com.hmdp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hmdp.dto.Result;
import com.hmdp.entity.ShopVisit;

public interface IShopVisitService extends IService<ShopVisit> {
    Result recordVisit(Long shopId);

    Result deleteVisit(Long shopId);

    Result queryWithVisits(Integer current);

}
