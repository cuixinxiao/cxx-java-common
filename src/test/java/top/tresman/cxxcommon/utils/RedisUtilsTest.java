package top.tresman.cxxcommon.utils;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.Assert;

import javax.annotation.Resource;

@SpringBootTest
@ActiveProfiles("test-redis")
public class RedisUtilsTest {

    @Resource
    private RedisUtils redisUtils;

    @Test
    public void testStrOp() {
        String key = "cxxTestString";
        Long values = System.currentTimeMillis();

        redisUtils.set(key, values);

        Assert.isTrue(redisUtils.exists(key), "设置值失败");

        Long getVal = redisUtils.get(key, Long.class);
        Assert.isTrue(values.equals(getVal), "set设置的值和get获取的值不一致");

        redisUtils.delete(key);

        Assert.isTrue(!redisUtils.exists(key), "删除key失败");

        String incrKey = "cxxIncr";
        Long incr = redisUtils.incr(incrKey);
        Assert.isTrue(incr.equals(1L), "自增值错误");

        incr = redisUtils.incr(incrKey);
        Assert.isTrue(incr.equals(2L), "自增值错误");

        incr = redisUtils.decr(incrKey);
        Assert.isTrue(incr.equals(1L), "自减值错误");

        incr = redisUtils.incr(incrKey, 5L);
        Assert.isTrue(incr.equals(6L), "自增值错误");

        incr = redisUtils.decr(incrKey, 2L);
        Assert.isTrue(incr.equals(4L), "自减值错误");

        redisUtils.expire(incrKey, 1L);
        try {
            Thread.sleep(1100L);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        Assert.isTrue(!redisUtils.exists(incrKey), "key过期未删除");

        redisUtils.delete(incrKey);
    }
}
