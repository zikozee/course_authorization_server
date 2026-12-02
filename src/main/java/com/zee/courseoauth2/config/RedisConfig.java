package com.zee.courseoauth2.config;


import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import redis.clients.jedis.ConnectionPoolConfig;

import java.time.Duration;

/**
 * @dev : Ezekiel Eromosei
 * @date : 02 Dec, 2026
 */

@Configuration
@EnableCaching
@RequiredArgsConstructor
public class RedisConfig {

    private final Environment env;

    @Bean(name = "connectionFactory")
    RedisConnectionFactory redisConnectionFactory(ConnectionPoolConfig connectionPoolConfig){

        JedisClientConfiguration jedisConfig = baseJedisClientConfig()
                .connectTimeout(Duration.ofMillis(env.getProperty("redis.connection-timeout", Integer.class, 5000)))
                .readTimeout(Duration.ofMillis(env.getProperty("redis.read-timeout", Integer.class, 5000)))
                .usePooling()
                .poolConfig(connectionPoolConfig)
                .and()
                .build();


        RedisStandaloneConfiguration configuration = new RedisStandaloneConfiguration();
        configuration.setHostName(env.getProperty("redis.host", "localhost"));
        configuration.setPort(env.getProperty("redis.port", Integer.class, 6379));
        configuration.setDatabase(env.getProperty("redis.database-index", Integer.class, 0));


        String nodeUsername = env.getProperty("redis.username", "");
        String nodePassword = env.getProperty("redis.password", "");

        if(StringUtils.isNotBlank(nodeUsername) && StringUtils.isNotBlank(nodePassword)){
            configuration.setUsername(nodeUsername);
            configuration.setPassword(nodePassword);
        }

        return new JedisConnectionFactory(configuration, jedisConfig);
    }



    @Bean
    ConnectionPoolConfig connectionPoolConfig() {
        ConnectionPoolConfig config = new ConnectionPoolConfig();
        config.setMaxTotal(env.getProperty("redis.max.total", Integer.class, 10));
        config.setMaxIdle(env.getProperty("redis.max.idle", Integer.class, 2));
        return config;
    }


    @Bean
    RedisTemplate<String, String> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        template.setEnableTransactionSupport(true);
        template.afterPropertiesSet();

        return template;
    }


    @Bean
    RedisCacheManager redisCacheManager(RedisConnectionFactory connectionFactory) {
        return RedisCacheManager.create(connectionFactory);
    }


    private JedisClientConfiguration.JedisClientConfigurationBuilder baseJedisClientConfig(){
        JedisClientConfiguration.JedisClientConfigurationBuilder builder
                = JedisClientConfiguration.builder();

        Boolean redisUseSsl = env.getProperty("redis.use-ssl", Boolean.class, false);

        if(redisUseSsl){
            builder.useSsl();
        }

        return builder;
    }
}
