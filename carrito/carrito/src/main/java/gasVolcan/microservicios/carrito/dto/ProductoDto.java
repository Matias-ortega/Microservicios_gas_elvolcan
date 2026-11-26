package gasVolcan.microservicios.carrito.dto;

import java.math.BigDecimal;

public record ProductoDto(
    Long id,
    String nombre,
    String descripcion,
    BigDecimal precio,
    Integer stock,
    String imagen
) {}