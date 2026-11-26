package gasVolcan.microservicios.productos.dto;

import java.math.BigDecimal;

import gasVolcan.microservicios.productos.model.Producto;

public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        Integer stock,
        String imagen
) {
    public static ProductoResponse from(Producto p) {
        return new ProductoResponse(
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                p.getStock(),
                p.getImagen());
    }
}

