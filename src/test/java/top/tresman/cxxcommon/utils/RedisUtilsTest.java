package top.tresman.cxxcommon.utils;

import org.apache.commons.collections4.CollectionUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.Cursor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.*;

@RunWith(SpringRunner.class)
@SpringBootTest
@ActiveProfiles("test-redis")
public class RedisUtilsTest {

    @Resource
    private RedisUtils redisUtils;

    @Test
    public void testStrOps() {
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

    @Test
    public void testHashOps() {
        String key = "cxxHash";
        redisUtils.hSet(key, "id", "1");
        redisUtils.hSet(key, "name", "张三");

        Assert.isTrue(redisUtils.hExists(key, "id"), "hset设置失败");
        String id = redisUtils.hGet(key, "id", String.class);
        Assert.isTrue(Objects.equals(id, "1"), "hget获取错误");

        Map<String, Object> inMap = new HashMap<>();
        inMap.put("id", "2");
        inMap.put("name", "李四");

        redisUtils.hMSet(key, inMap);
        id = redisUtils.hGet(key, "id", String.class);
        Assert.isTrue("2".equals(id), "hmset设置失败");

        List<String> hmget = redisUtils.hMGet(key, inMap.keySet(), String.class);
        Assert.isTrue(hmget.contains("2"), "hmget获取错误");
        Assert.isTrue(hmget.contains("李四"), "hmget获取错误");

        Map<String, String> resMap = new HashMap<>();
        Cursor<Map.Entry<Object, Object>> cursor = redisUtils.hScan(key);
        while (cursor.hasNext()) {
            Map.Entry<Object, Object> next = cursor.next();
            resMap.put(next.getKey().toString(), next.getValue().toString());
        }

        Assert.isTrue("2".equals(resMap.get("id")), "hscan获取失败");
        Assert.isTrue("李四".equals(resMap.get("name")), "hscan获取失败");

        Set<String> hkeys = redisUtils.hKeys(key);
        Assert.isTrue(CollectionUtils.isEqualCollection(inMap.keySet(), hkeys), "hkeys获取错误");

        List<String> hvalues = redisUtils.hValues(key, String.class);
        Assert.isTrue(CollectionUtils.isEqualCollection(inMap.values(), hvalues), "hvalues获取错误");

        Long hsize = redisUtils.hLen(key);
        Assert.isTrue(Objects.equals(hsize, (long) 2), "hsize方法错误");

        redisUtils.hDel(key, "id");
        Assert.isTrue(!redisUtils.hExists(key, "id"), "hdel删除失败");

        redisUtils.delete(key);
    }
}
