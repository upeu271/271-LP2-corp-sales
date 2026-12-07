package pe.edu.upeu.sales.catalogo.categoria.service;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResponse;
import tools.jackson.databind.json.JsonMapper;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Semana 13: lo que se guarda en Redis se vuelve a leer como el MISMO tipo (records, Jackson 3).
 * No necesita Redis: usa directamente la configuración que CategoriaCacheConfig da a la caché.
 */
class CategoriaCacheSerializacionTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void listaDeCategorias_seGuardaComoJsonLegibleYSeLeeComoRecords() {
        RedisCacheConfiguration config = CategoriaCacheConfig.json(mapper,
                mapper.getTypeFactory().constructCollectionType(List.class, CategoriaResponse.class),
                Duration.ofMinutes(30));
        // Stream.toList() devuelve una lista inmutable interna de Java: el caso que rompe al serializador genérico.
        List<CategoriaResponse> lista = Stream.of(new CategoriaResponse(1L, "Bebidas", "Gaseosas, jugos y agua")).toList();

        ByteBuffer bytes = config.getValueSerializationPair().write(lista);
        String json = StandardCharsets.UTF_8.decode(bytes.duplicate()).toString();
        Object leida = config.getValueSerializationPair().read(bytes);

        assertThat(json).isEqualTo("[{\"id\":1,\"nombre\":\"Bebidas\",\"descripcion\":\"Gaseosas, jugos y agua\"}]");
        assertThat(leida).isEqualTo(lista);
        assertThat(((List<?>) leida).getFirst()).isInstanceOf(CategoriaResponse.class);   // no un LinkedHashMap
        assertThat(config.getTtlFunction().getTimeToLive(lista, null)).isEqualTo(Duration.ofMinutes(30));
        assertThat(config.getKeyPrefixFor("categorias")).isEqualTo("sales::categorias::");
    }
}
