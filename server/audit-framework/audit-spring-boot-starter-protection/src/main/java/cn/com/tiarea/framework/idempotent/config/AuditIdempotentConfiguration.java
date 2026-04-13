package cn.com.tiarea.framework.idempotent.config;

import cn.com.tiarea.framework.idempotent.core.aop.IdempotentAspect;
import cn.com.tiarea.framework.idempotent.core.keyresolver.impl.DefaultIdempotentKeyResolver;
import cn.com.tiarea.framework.idempotent.core.keyresolver.impl.ExpressionIdempotentKeyResolver;
import cn.com.tiarea.framework.idempotent.core.keyresolver.IdempotentKeyResolver;
import cn.com.tiarea.framework.idempotent.core.keyresolver.impl.UserIdempotentKeyResolver;
import cn.com.tiarea.framework.idempotent.core.redis.IdempotentRedisDAO;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import cn.com.tiarea.framework.redis.config.AuditRedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;

@AutoConfiguration(after = AuditRedisAutoConfiguration.class)
public class AuditIdempotentConfiguration {

    @Bean
    public IdempotentAspect idempotentAspect(List<IdempotentKeyResolver> keyResolvers, IdempotentRedisDAO idempotentRedisDAO) {
        return new IdempotentAspect(keyResolvers, idempotentRedisDAO);
    }

    @Bean
    public IdempotentRedisDAO idempotentRedisDAO(StringRedisTemplate stringRedisTemplate) {
        return new IdempotentRedisDAO(stringRedisTemplate);
    }

    // ========== 各种 IdempotentKeyResolver Bean ==========

    @Bean
    public DefaultIdempotentKeyResolver defaultIdempotentKeyResolver() {
        return new DefaultIdempotentKeyResolver();
    }

    @Bean
    public UserIdempotentKeyResolver userIdempotentKeyResolver() {
        return new UserIdempotentKeyResolver();
    }

    @Bean
    public ExpressionIdempotentKeyResolver expressionIdempotentKeyResolver() {
        return new ExpressionIdempotentKeyResolver();
    }

}
