package com.hmdp;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hmdp.entity.Shop;
import com.hmdp.service.IShopService;
import com.hmdp.utils.RedisConstants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ShopStatusControllerTest {
    private static final String TEST_SHOP_NAME = "Mentor-Status-API-Test";

    @Resource
    private MockMvc mockMvc;

    @Resource
    private IShopService shopService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    private Long testShopId;

    private static final String TEST_CLOSED_SHOP_NAME = "Mentor-Status-Closed-Test";
    // 测试名称
    private Long closedShopId;
    // 休息中商铺Id

    //模拟真实请求的访问链路

    @BeforeEach //在每次调用方法之前先调用这个
    void setUp() {
        shopService.remove(
                new QueryWrapper<Shop>()
                        .in("name", TEST_SHOP_NAME, TEST_CLOSED_SHOP_NAME)
        );// 先清理两种测试名称（一开始的商铺和新增的已休息商铺）

        Shop shop = new Shop()
                .setName(TEST_SHOP_NAME)
                .setTypeId(99999L)
                .setImages("test-image")
                .setArea("测试商圈")
                .setAddress("测试地址")
                .setX(120.15)
                .setY(30.31)
                .setAvgPrice(50L)
                .setSold(0)
                .setComments(0)
                .setScore(40)
                .setOpenHours("10:00-22:00")
                .setStatus(1);

        shopService.save(shop);
        testShopId = shop.getId();
        //创建新shop，保存到数据库中，获取id

        Shop closedShop = new Shop()
                .setName(TEST_CLOSED_SHOP_NAME)
                .setTypeId(99999L)
                .setImages("test-image")
                .setArea("测试商圈")
                .setAddress("休息测试地址")
                .setX(120.16)
                .setY(30.32)
                .setAvgPrice(50L)
                .setSold(0)
                .setComments(0)
                .setScore(40)
                .setOpenHours("10:00-22:00")
                .setStatus(0);

        shopService.save(closedShop);
        closedShopId = closedShop.getId();
        // 创建休息中商铺，验证类型列表中只返回营业中商铺
    }

    @AfterEach //在每次执行完方法之后就调用这个方法
    void tearDown() {
        if (testShopId != null) {
            shopService.removeById(testShopId);
            stringRedisTemplate.delete(
                    RedisConstants.CACHE_SHOP_KEY + testShopId
            );
        }
        // 如果id存在，就删除先前数据库里面加的shop信息，和缓存中的shop信息
        if (closedShopId != null) {
            shopService.removeById(closedShopId);
            stringRedisTemplate.delete(
                    RedisConstants.CACHE_SHOP_KEY + closedShopId
            );
        }
        // closedShop同理
    }

    @Test
    void rejectsIllegalStatus() throws Exception {
        String body = "{\"id\":" + testShopId + ",\"status\":2}";
        // 执行非法请求status = 2，看结果是否为非法
        mockMvc.perform(
                        MockMvcRequestBuilders.put("/shop")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.success").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errorMsg").value("营业状态非法"));

        Shop saved = shopService.getById(testShopId);
        assertEquals(Integer.valueOf(1), saved.getStatus());
    }

    @Test
    void updatesStatusAndEvictsCache() throws Exception {
        String cacheKey = RedisConstants.CACHE_SHOP_KEY + testShopId;

        stringRedisTemplate.opsForValue().set(cacheKey, "stale-cache");
        assertTrue(stringRedisTemplate.hasKey(cacheKey));

        String body = "{\"id\":" + testShopId + ",\"status\":0}";
        // 检查合法请求的返回结果是否正常
        mockMvc.perform(
                        MockMvcRequestBuilders.put("/shop")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.success").value(true));

        Shop saved = shopService.getById(testShopId);
        assertEquals(Integer.valueOf(0), saved.getStatus());
        assertFalse(stringRedisTemplate.hasKey(cacheKey));
    }

    @Test
    void rejectsMissingShop() throws Exception {
        long missingShopId = Long.MAX_VALUE;
        String body = "{\"id\":" + missingShopId + ",\"status\":1}";
        // 请求修改一个不存在的商铺
        mockMvc.perform(
                        MockMvcRequestBuilders.put("/shop")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.success").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errorMsg").value("店铺不存在"));

        assertNull(shopService.getById(missingShopId));
    }

    @Test
    void typeListExcludesClosedShops() throws Exception {
        mockMvc.perform(
                        MockMvcRequestBuilders.get("/shop/of/type")
                                .queryParam("typeId", "99999")
                                .queryParam("current", "1")
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.success").value(true))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].id").value(testShopId));
    }
    // 验证类型列表不会返回status=0的商铺
}
