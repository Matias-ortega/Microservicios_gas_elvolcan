package gasVolcan.microservicios.pedido.dto;

import java.math.BigDecimal;
import java.util.List;

public class PedidoDtos {
    public record PagarRequest(String cliente, String email, String direccion, String tarjeta) {}
    public record EstadoRequest(String estado) {}
    public record AsignarRequest(String repartidor) {}
    public record CarritoItemDto(Long productoId, String nombre, BigDecimal precio, Integer cantidad) {}
    public record CarritoDto(Long usuarioId, List<CarritoItemDto> items, BigDecimal total) {}
}