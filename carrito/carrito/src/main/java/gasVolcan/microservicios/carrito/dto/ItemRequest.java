package gasVolcan.microservicios.carrito.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemRequest(
    @NotNull(message = "El productoId es obligatorio") Long productoId,
    @NotNull(message = "La cantidad es obligatoria") @Min(value = 1, message = "La cantidad mínima es 1") Integer cantidad
) {}