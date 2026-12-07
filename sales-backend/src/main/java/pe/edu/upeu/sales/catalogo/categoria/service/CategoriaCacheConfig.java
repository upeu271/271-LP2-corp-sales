package pe.edu.upeu.sales.catalogo.categoria.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResponse;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.List;

import static pe.edu.upeu.sales.catalogo.categoria.service.CategoriaServiceImpl.CACHE_LISTA;
import static pe.edu.upeu.sales.catalogo.categoria.service.CategoriaServiceImpl.CACHE_POR_ID;

/**
 * Cachés del catálogo en Redis (semana 13): "categorias" guarda List&lt;CategoriaResponse&gt; y
 * "categoria" un CategoriaResponse por id. El TTL sale de sales.cache.ttl.* (application.yml).
 *
 * Cada caché guarda JSON de un tipo CONOCIDO (JacksonJsonRedisSerializer + JavaType), no JSON "genérico"
 * con el nombre de la clase adentro. Así funciona con records y con las listas de Stream.toList(), nadie
 * puede colar en Redis un JSON que instancie una clase arbitraria al leerse, y con redis-cli se lee
 * [{"id":1,"nombre":"Bebidas",...}].
 */
@Configuration
class CategoriaCacheConfig {

    @Bean
    RedisCacheManagerBuilderCustomizer cachesDeCategoria(
            @Value("${sales.cache.ttl.categorias:${sales.cache.ttl-por-defecto:10m}}") Duration ttlLista,
            @Value("${sales.cache.ttl.categoria:${sales.cache.ttl-por-defecto:10m}}") Duration ttlPorId) {
        JsonMapper mapper = JsonMapper.builder().build();   // Jackson 3: java.time ya viene incluido
        JavaType lista = mapper.getTypeFactory().constructCollectionType(List.class, CategoriaResponse.class);
        JavaType una = mapper.getTypeFactory().constructType(CategoriaResponse.class);
        return builder -> builder
                .withCacheConfiguration(CACHE_LISTA, json(mapper, lista, ttlLista))
                .withCacheConfiguration(CACHE_POR_ID, json(mapper, una, ttlPorId));
    }

    /** Claves "sales::categorias::SimpleKey []", valores JSON del tipo indicado, sin cachear null. */
    static RedisCacheConfiguration json(JsonMapper mapper, JavaType tipo, Duration ttl) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .prefixCacheNameWith("sales::")
                .entryTtl(ttl)
                .disableCachingNullValues()
                .serializeValuesWith(SerializationPair.fromSerializer(new JacksonJsonRedisSerializer<>(mapper, tipo)));
    }
}
