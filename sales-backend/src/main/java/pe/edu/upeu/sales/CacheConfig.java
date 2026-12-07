package pe.edu.upeu.sales;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Caché de la aplicación (semana 13).
 *
 * <ul>
 *   <li>{@code @EnableCaching} activa @Cacheable / @CacheEvict: Spring envuelve cada service en un proxy
 *       que, antes de ejecutar el método, busca el resultado en la caché.</li>
 *   <li>Con spring.cache.type=redis (dev y prod) el CacheManager es un RedisCacheManager autoconfigurado.
 *       Cada módulo declara SUS cachés (nombre, TTL y tipo JSON) con su propio
 *       RedisCacheManagerBuilderCustomizer: CategoriaCacheConfig y VentaCacheConfig. Aquí solo van las
 *       reglas comunes. En las pruebas (spring.cache.type=simple) no hay Redis y los customizers no se aplican.</li>
 * </ul>
 */
@Slf4j
@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

    @Bean
    RedisCacheManagerBuilderCustomizer reglasComunesDeCache() {
        return builder -> builder
                .disableCreateOnMissingCache()  // @Cacheable("x") sin declarar "x" en un módulo -> error claro
                .transactionAware()            // put/evict se aplican DESPUÉS del commit de la transacción
                .enableStatistics();           // métricas cache.gets{result=hit|miss} en /actuator/metrics
    }

    /**
     * Si Redis se cae, la caché NO debe tumbar la API: se registra el problema y el método se ejecuta
     * contra la base (más lento, pero responde). Sin esto, cada GET /categorias daría 500.
     */
    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException e, Cache cache, Object key) {
                log.warn("Caché '{}' no disponible al leer {}: {}. Se consulta la base.", cache.getName(), key, e.getMessage());
            }

            @Override
            public void handleCachePutError(RuntimeException e, Cache cache, Object key, Object value) {
                log.warn("Caché '{}' no disponible al guardar {}: {}", cache.getName(), key, e.getMessage());
            }

            @Override
            public void handleCacheEvictError(RuntimeException e, Cache cache, Object key) {
                log.warn("Caché '{}' no disponible al invalidar {}: {}", cache.getName(), key, e.getMessage());
            }

            @Override
            public void handleCacheClearError(RuntimeException e, Cache cache) {
                log.warn("Caché '{}' no disponible al vaciarla: {}", cache.getName(), e.getMessage());
            }
        };
    }
}
