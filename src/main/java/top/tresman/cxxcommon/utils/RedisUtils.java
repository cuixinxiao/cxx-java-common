package top.tresman.cxxcommon.utils;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Component
public class RedisUtils {

    private static final Long DEFAULT_EXPIRE_SECONDS = 7200L;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    public <T> T get(String k, Class<T> clazz) {
        Object o = redisTemplate.opsForValue().get(k);
        return clazz.cast(o);
    }

    public void set(String k, Object obj) {
        redisTemplate.opsForValue().set(k, obj, DEFAULT_EXPIRE_SECONDS, TimeUnit.SECONDS);
    }

    public void set(String k, Object obj, Long seconds) {
        redisTemplate.opsForValue().set(k, obj, seconds, TimeUnit.SECONDS);
    }

    public Long getExpire(String k) {
        return redisTemplate.getExpire(k);
    }

    public void expire(String k, Long seconds) {
        redisTemplate.expire(k, seconds, TimeUnit.SECONDS);
    }

    public void expireAt(String k, Date expireAt) {
        redisTemplate.expireAt(k, expireAt);
    }

    public Long incr(String k) {
        return redisTemplate.opsForValue().increment(k);
    }

    public Long incr(String k, Long delta) {
        return redisTemplate.opsForValue().increment(k, delta);
    }

    public Long decr(String k) {
        return redisTemplate.opsForValue().decrement(k);
    }

    public Long decr(String k, Long delta) {
        return redisTemplate.opsForValue().decrement(k, delta);
    }

    public void delete(String k) {
        redisTemplate.delete(k);
    }
}
