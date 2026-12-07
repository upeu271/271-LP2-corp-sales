package pe.edu.upeu.sales.ventas.venta.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import pe.edu.upeu.sales.ventas.venta.dto.VentaAgregado;
import pe.edu.upeu.sales.ventas.venta.dto.VentaReporte;
import pe.edu.upeu.sales.ventas.venta.dto.VentaResumen;
import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/** Semana 13: el reporte (fechas, BigDecimal, enum) sobrevive la ida y vuelta por el JSON de Redis. */
class VentaCacheSerializacionTest {

    @Test
    void reporte_conFechasYDecimales_sobreviveIdaYVuelta() {
        RedisCacheManagerBuilderCustomizer customizer = new VentaCacheConfig().cacheDelReporte(Duration.ofMinutes(2));
        RedisCacheManager.RedisCacheManagerBuilder builder =
                RedisCacheManager.builder(mock(org.springframework.data.redis.connection.RedisConnectionFactory.class));
        customizer.customize(builder);
        RedisCacheConfiguration config = builder.getCacheConfigurationFor(VentaServiceImpl.REPORTE).orElseThrow();

        var reporte = new VentaReporte(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30),
                new VentaAgregado(1, new BigDecimal("25.50")),
                List.of(new VentaResumen(7L, LocalDateTime.of(2026, 11, 20, 10, 30), EstadoVenta.REGISTRADA,
                        new BigDecimal("25.50"), 2)));

        ByteBuffer bytes = config.getValueSerializationPair().write(reporte);
        String json = StandardCharsets.UTF_8.decode(bytes.duplicate()).toString();

        assertThat(config.getValueSerializationPair().read(bytes)).isEqualTo(reporte);
        assertThat(json).contains("\"desde\":\"2026-11-01\"", "\"fecha\":\"2026-11-20T10:30:00\"", "\"estado\":\"REGISTRADA\"");
        assertThat(config.getTtlFunction().getTimeToLive(reporte, null)).isEqualTo(Duration.ofMinutes(2));
    }
}
