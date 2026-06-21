package br.com.veiculo.config;

import java.time.Duration;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

@Configuration
@EnableCaching
public class CacheConfig {

	@Bean
	RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory, CambioProperties properties) {

		RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
				.entryTtl(Duration.ofMinutes(properties.cacheTtlMinutes()));

		return RedisCacheManager.builder(connectionFactory).cacheDefaults(config).build();
	}
	
}