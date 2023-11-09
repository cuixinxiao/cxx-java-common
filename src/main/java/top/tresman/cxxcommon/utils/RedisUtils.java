package top.tresman.cxxcommon.utils;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
public class RedisUtils {

    private static final Long DEFAULT_EXPIRE_SECONDS = 7200L;

    private static final Long DEFAULT_LOCK_OVERTIME = 10L;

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
        if (seconds == -1) {
            redisTemplate.opsForValue().set(k, obj);
            return;
        }

        redisTemplate.opsForValue().set(k, obj, seconds, TimeUnit.SECONDS);
    }

    public Boolean exists(String k) {
        return redisTemplate.hasKey(k);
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

    public boolean lock(String lockKey, Long value) {
        return lock(lockKey, value, DEFAULT_LOCK_OVERTIME);
    }

    public boolean lock(String lockKey, Long value, Long overtime) {
        if (overtime == null) {
            overtime = DEFAULT_LOCK_OVERTIME;
        }
        Boolean isLock = redisTemplate.opsForValue().setIfAbsent(lockKey, value, overtime, TimeUnit.SECONDS);

        return Boolean.TRUE.equals(isLock);
    }

    public void unlock(String lockKey, Long value) {
        Long oldValue = get(lockKey, Long.class);
        if (oldValue == null) {
            return;
        }

        if (!value.equals(oldValue)) {
            return;
        }

        delete(lockKey);
    }

    public <T> T hget(String key, String hashKey, Class<T> clazz) {
        Object o = redisTemplate.opsForHash().get(key, hashKey);
        return clazz.cast(o);
    }

    public void hset(String key, String hashKey, Object obj) {
        redisTemplate.opsForHash().put(key, hashKey, obj);
    }

    public <T> List<T> hvalues(String key, Class<T> clazz) {
        List<T> res = new ArrayList<>();
        List<Object> values = redisTemplate.opsForHash().values(key);
        if (CollectionUtils.isEmpty(values)) {
            return res;
        }

        for (Object value : values) {
            res.add(clazz.cast(value));
        }

        return res;
    }

    @SuppressWarnings("ConfusingArgumentToVarargsMethod")
    public void hdel(String key, String... hashKey) {
        redisTemplate.opsForHash().delete(key, hashKey);
    }

    public Cursor<Map.Entry<Object, Object>> hscan(String key) {
        return redisTemplate.opsForHash().scan(key, ScanOptions.NONE);
    }

    public <T> void hscan(Cursor<Map.Entry<Object, Object>> cursor, Class<T> clazz, Map<String, T> resultMap) {
        Map.Entry<Object, Object> next = cursor.next();
        String key = next.getKey().toString();
        T value = clazz.cast(next.getValue());

        resultMap.put(key, value);
    }

    public Boolean hexists(String key, String hashKey) {
        return redisTemplate.opsForHash().hasKey(key, hashKey);
    }

    public Set<String> hkeys(String key) {
        Set<Object> keys = redisTemplate.opsForHash().keys(key);
        if (CollectionUtils.isEmpty(keys)) {
            return null;
        }

        return keys.stream().map(Object::toString).collect(Collectors.toSet());
    }

    public <T> List<T> hmget(String key, Collection<String> hashKeyList, Class<T> clazz) {
        if (CollectionUtils.isEmpty(hashKeyList)) {
            return null;
        }
        List<Object> list = hashKeyList.stream().map(d -> (Object) d).collect(Collectors.toList());
        List<Object> objectList = redisTemplate.opsForHash().multiGet(key, list);
        if (CollectionUtils.isEmpty(objectList)) {
            return null;
        }

        return objectList.stream().map(clazz::cast).collect(Collectors.toList());
    }

    public void hmset(String key, Map<String, Object> keyValueMap) {
        redisTemplate.opsForHash().putAll(key, keyValueMap);
    }

    public Long hsize(String key) {
        return redisTemplate.opsForHash().size(key);
    }
}
