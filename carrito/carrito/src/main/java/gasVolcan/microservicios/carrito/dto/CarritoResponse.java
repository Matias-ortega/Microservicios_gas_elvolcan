package gasVolcan.microservicios.carrito.dto;

import java.math.BigDecimal;
import java.util.List;

public record CarritoResponse(
    Long usuarioId,
    List<ItemResponse> items,
    Integer cantidadTotal,
    BigDecimal total
) {}