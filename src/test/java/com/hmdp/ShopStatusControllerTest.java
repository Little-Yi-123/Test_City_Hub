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

    //模拟真实请求的访问链路

    @BeforeEach //在每次调用方法之前先调用这个
    void setUp() {
        shopService.remove( //移除上次可能没删干净的shop
                new QueryWrapper<Shop>().eq("name", TEST_SHOP_NAME)
        );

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
}
