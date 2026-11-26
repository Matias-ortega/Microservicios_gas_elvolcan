package gasVolcan.microservicios.carrito.dto;

import java.math.BigDecimal;

public record ItemResponse(
    Long productoId,
    String nombre,
    String descripcion,
    BigDecimal precio,
    String imagen,
    Integer cantidad,
    Integer stock,
    BigDecimal subtotal
) {}