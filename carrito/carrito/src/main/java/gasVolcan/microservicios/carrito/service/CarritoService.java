package gasVolcan.microservicios.carrito.service;

import gasVolcan.microservicios.carrito.client.ProductosClient;
import gasVolcan.microservicios.carrito.dto.*;
import gasVolcan.microservicios.carrito.exception.ApiException;
import gasVolcan.microservicios.carrito.model.CarritoItem;
import gasVolcan.microservicios.carrito.repository.CarritoItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarritoService {

    private final CarritoItemRepository repo;
    private final ProductosClient productosClient;

    @Transactional(readOnly = true)
    public CarritoResponse obtener(Long usuarioId) {
        List<CarritoItem> items = repo.findByUsuarioIdOrderByIdAsc(usuarioId);
        if (items.isEmpty()) {
            return new CarritoResponse(usuarioId, List.of(), 0, BigDecimal.ZERO);
        }

        List<Long> ids = items.stream().map(CarritoItem::getProductoId).toList();
        Map<Long, ProductoDto> productosMap = productosClient.obtenerPorIds(ids).stream()
                .collect(Collectors.toMap(ProductoDto::id, Function.identity()));

        List<ItemResponse> detalle = items.stream().map(item -> {
            ProductoDto p = productosMap.get(item.getProductoId());
            String nombre = p != null ? p.nombre() : "Producto #" + item.getProductoId();
            String descripcion = p != null && p.descripcion() != null ? p.descripcion() : "";
            BigDecimal precio = p != null ? p.precio() : BigDecimal.ZERO;
            String imagen = p != null ? p.imagen() : "";
            Integer stock = p != null && p.stock() != null ? p.stock() : 0;
            BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(item.getCantidad()));

            return new ItemResponse(
                    item.getProductoId(),
                    nombre,
                    descripcion,
                    precio,
                    imagen,
                    item.getCantidad(),
                    stock,
                    subtotal
            );
        }).toList();

        int cantidadTotal = detalle.stream().mapToInt(ItemResponse::cantidad).sum();
        BigDecimal total = detalle.stream().map(ItemResponse::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CarritoResponse(usuarioId, detalle, cantidadTotal, total);
    }

    @Transactional
    public CarritoResponse agregar(Long usuarioId, Long productoId, int cantidad) {
        productosClient.descontarStock(productoId, cantidad);

        CarritoItem item = repo.findByUsuarioIdAndProductoId(usuarioId, productoId)
                .orElseGet(() -> CarritoItem.builder()
                        .usuarioId(usuarioId)
                        .productoId(productoId)
                        .cantidad(0)
                        .build());

        item.setCantidad(item.getCantidad() + cantidad);
        repo.save(item);

        return obtener(usuarioId);
    }

    @Transactional
    public CarritoResponse actualizar(Long usuarioId, Long productoId, int nuevaCantidad) {
        if (nuevaCantidad == 0) {
            return quitar(usuarioId, productoId);
        }

        CarritoItem item = repo.findByUsuarioIdAndProductoId(usuarioId, productoId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "El producto no está en el carrito"));

        int diferencia = nuevaCantidad - item.getCantidad();
        if (diferencia > 0) {
            productosClient.descontarStock(productoId, diferencia);
        } else if (diferencia < 0) {
            productosClient.reponerStock(productoId, Math.abs(diferencia));
        }

        item.setCantidad(nuevaCantidad);
        repo.save(item);

        return obtener(usuarioId);
    }

    @Transactional
    public CarritoResponse quitar(Long usuarioId, Long productoId) {
        CarritoItem item = repo.findByUsuarioIdAndProductoId(usuarioId, productoId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "El producto no está en el carrito"));

        productosClient.reponerStock(productoId, item.getCantidad());
        repo.delete(item);

        return obtener(usuarioId);
    }

    @Transactional
    public CarritoResponse vaciar(Long usuarioId) {
        List<CarritoItem> items = repo.findByUsuarioIdOrderByIdAsc(usuarioId);
        for (CarritoItem item : items) {
            productosClient.reponerStock(item.getProductoId(), item.getCantidad());
        }
        repo.deleteByUsuarioId(usuarioId);
        return new CarritoResponse(usuarioId, List.of(), 0, BigDecimal.ZERO);
    }

    @Transactional
    public CarritoResponse confirmar(Long usuarioId) {
        CarritoResponse resumen = obtener(usuarioId);
        repo.deleteByUsuarioId(usuarioId);
        return resumen;
    }
}