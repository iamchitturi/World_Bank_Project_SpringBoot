package com.bank.filter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.Refill;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager;
import io.lettuce.core.RedisClient;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);

    private final Map<String, Bucket> localCache = new ConcurrentHashMap<>();
    private ProxyManager<byte[]> proxyManager;
    private final RedisConnectionFactory redisConnectionFactory;

    public RateLimitFilter(RedisConnectionFactory redisConnectionFactory) {
        this.redisConnectionFactory = redisConnectionFactory;
    }

    @PostConstruct
    public void init() {
        try {
            if (redisConnectionFactory instanceof LettuceConnectionFactory lettuceFactory) {
                var conn = lettuceFactory.getConnection();
                conn.ping();
                conn.close();
                
                RedisClient redisClient = (RedisClient) lettuceFactory.getNativeClient();
                this.proxyManager = LettuceBasedProxyManager.builderFor(redisClient)
                        .withExpirationStrategy(io.github.bucket4j.distributed.ExpirationAfterWriteStrategy.basedOnTimeForRefillingBucketUpToMax(Duration.ofSeconds(10)))
                        .build();
                log.info("✅ Redis is available — Rate limiting will be distributed");
            }
        } catch (Exception e) {
            log.warn("⚠️ Redis is NOT available — Rate limiting will be in-memory local only. Error: {}", e.getMessage());
        }
    }

    public Bucket resolveBucket(String ip) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(120)
                .refillGreedy(120, Duration.ofMinutes(1))
                .build();
                
        if (proxyManager != null) {
            return proxyManager.builder().build(ip.getBytes(), BucketConfiguration.builder().addLimit(limit).build());
        }
        
        return localCache.computeIfAbsent(ip, key -> Bucket.builder().addLimit(limit).build());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        } else {
            ip = ip.split(",")[0].trim();
        }

        Bucket bucket = resolveBucket(ip);

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
        } else {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.getWriter().write("Rate limit exceeded");
        }
    }
}
