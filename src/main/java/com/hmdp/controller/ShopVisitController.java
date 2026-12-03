package com.hmdp.controller;

import com.hmdp.dto.Result;
import com.hmdp.service.IShopService;
import com.hmdp.service.IShopVisitService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/shop-visit")
public class ShopVisitController {

    @Resource
    private IShopVisitService shopVisitService;

    @PostMapping("/{shopId}")
    public Result addShopVisit(@PathVariable Long shopId) {
        return shopVisitService.recordVisit(shopId);
    }

    @DeleteMapping("/{shopId}")
    public Result deleteShopVisit(@PathVariable Long shopId) {
        return shopVisitService.deleteVisit(shopId);
    }

    @GetMapping("/list")
    public Result queryMyLists(@RequestParam(value = "current" , defaultValue = "1") Integer current) {
        return shopVisitService.queryWithVisits(current);
    }
}
