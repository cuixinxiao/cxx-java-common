package top.tresman.cxxcommon.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
@EnableCaching
public class RedisConfig {
    @Value("${redis.prefix:}")
    private String prefix;

    @Bean
    public RedisTemplate<String, Object> redisTemplate(
            RedisConnectionFactory connectionFactory) {

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // 创建自定义 ObjectMapper
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.activateDefaultTyping(
                objectMapper.getPolymorphicTypeValidator(),
                ObjectMapper.DefaultTyping.NON_FINAL
        );

        // ✅ 推荐方式：通过构造函数注入 ObjectMapper
        Jackson2JsonRedisSerializer<Object> serializer =
                new Jackson2JsonRedisSerializer<>(objectMapper, Object.class);

        // Key 序列化
        template.setKeySerializer(new StringRedisSerializer() {
            @Override
            public String deserialize(byte[] bytes) {
                String key = super.deserialize(bytes);
                assert key != null;
                return key.startsWith(prefix) ? key.substring(9) : key; // 去除前缀
            }

            @Override
            public byte[] serialize(String key) {
                return super.serialize(prefix + key); // 添加前缀
            }
        });
        // Value 序列化
        template.setValueSerializer(serializer);
        // Hash value 序列化
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();

        return template;
    }
}
