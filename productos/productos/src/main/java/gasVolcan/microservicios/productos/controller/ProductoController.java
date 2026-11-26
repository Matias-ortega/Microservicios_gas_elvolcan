package gasVolcan.microservicios.productos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import gasVolcan.microservicios.productos.dto.ProductoRequest;
import gasVolcan.microservicios.productos.dto.ProductoResponse;
import gasVolcan.microservicios.productos.dto.StockRequest;
import gasVolcan.microservicios.productos.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Catálogo de productos y control de stock")
public class ProductoController {

    private final ProductoService service;


    @Operation(summary = "Listar productos (opcional: filtrar por nombre)")
    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(required = false) String nombre) {
        return service.listar(nombre);
    }

    @Operation(summary = "Obtener varios productos por id (para el carrito). Ej: /lote?ids=1,2,3")
    @GetMapping("/lote")
    public List<ProductoResponse> obtenerPorIds(@RequestParam List<Long> ids) {
        return service.obtenerPorIds(ids);
    }

    @Operation(summary = "Obtener un producto por id")
    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }



    @Operation(summary = "Crear producto (ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest request) {
        return service.crear(request);
    }

    @Operation(summary = "Modificar producto (ADMIN)")
    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id,
                                       @Valid @RequestBody ProductoRequest request) {
        return service.actualizar(id, request);
    }

    @Operation(summary = "Eliminar producto (ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    

    @Operation(summary = "Descontar stock al comprar. 409 si no hay stock suficiente")
    @PostMapping("/{id}/stock/descontar")
    public ProductoResponse descontarStock(@PathVariable Long id,
                                           @Valid @RequestBody StockRequest request) {
        return service.descontarStock(id, request.cantidad());
    }

    @Operation(summary = "Reponer stock (ej: al quitar un ítem del carrito o cancelar la compra)")
    @PostMapping("/{id}/stock/reponer")
    public ProductoResponse reponerStock(@PathVariable Long id,
                                         @Valid @RequestBody StockRequest request) {
        return service.reponerStock(id, request.cantidad());
    }
}
