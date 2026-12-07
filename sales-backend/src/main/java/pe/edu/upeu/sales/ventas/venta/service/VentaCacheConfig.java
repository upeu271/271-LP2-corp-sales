package pe.edu.upeu.sales.ventas.venta.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import pe.edu.upeu.sales.ventas.venta.dto.VentaReporte;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;

/** Caché "reporte-ventas" en Redis (semana 13): un VentaReporte por rango (desde, hasta), TTL corto. */
@Configuration
class VentaCacheConfig {

    @Bean
    RedisCacheManagerBuilderCustomizer cacheDelReporte(
            @Value("${sales.cache.ttl.reporte-ventas:${sales.cache.ttl-por-defecto:10m}}") Duration ttl) {
        JsonMapper mapper = JsonMapper.builder().build();
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .prefixCacheNameWith("sales::")
                .entryTtl(ttl)
                .disableCachingNullValues()
                .serializeValuesWith(SerializationPair.fromSerializer(
                        new JacksonJsonRedisSerializer<>(mapper, VentaReporte.class)));
        return builder -> builder.withCacheConfiguration(VentaServiceImpl.REPORTE, config);
    }
}
