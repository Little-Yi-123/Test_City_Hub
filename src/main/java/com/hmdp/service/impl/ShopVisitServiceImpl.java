package com.hmdp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.dto.Result;
import com.hmdp.entity.ShopVisit;
import com.hmdp.mapper.ShopVisitMapper;
import com.hmdp.service.IShopService;
import com.hmdp.service.IShopVisitService;
import com.hmdp.utils.SystemConstants;
import com.hmdp.utils.UserHolder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class ShopVisitServiceImpl extends ServiceImpl<ShopVisitMapper, ShopVisit> implements IShopVisitService {
    @Resource
    private IShopService shopService;

    @Override
    public Result recordVisit(Long shopId){
        if(shopId == null){
            return Result.fail("商铺id不能为空");
        }
        if(shopService.getById(shopId) == null){
            return Result.fail("商铺不存在");
        }
        Long userId = UserHolder.getUser().getId();
        baseMapper.upsert(userId, shopId);
        return Result.ok();
    }

    @Override
    public Result deleteVisit(Long shopId){
        Long userId = UserHolder.getUser().getId();

        remove(new QueryWrapper<ShopVisit>()
                .eq("shop_id",shopId)
                .eq("user_id",userId));
        //MP的lambda链式调用
        return Result.ok();
    }

    @Override
    public Result queryWithVisits(Integer current){

        if(current == null||current < 1){
            current = 1;
        }

        Long userId = UserHolder.getUser().getId();

        Page<ShopVisit> page = query()
                .eq("user_id",userId)
                .orderByDesc("last_visit_time")
                .page(new Page<>(current, SystemConstants.DEFAULT_PAGE_SIZE));

        return Result.ok(page.getRecords());
    }
}
