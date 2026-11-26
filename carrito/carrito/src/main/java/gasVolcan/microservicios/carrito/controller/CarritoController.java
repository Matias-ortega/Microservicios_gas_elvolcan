package gasVolcan.microservicios.carrito.controller;

import gasVolcan.microservicios.carrito.dto.*;
import gasVolcan.microservicios.carrito.exception.ApiException;
import gasVolcan.microservicios.carrito.service.CarritoService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService service;

    @Operation(summary = "Ver mi carrito")
    @GetMapping
    public CarritoResponse obtener(@AuthenticationPrincipal Jwt jwt) {
        return service.obtener(uid(jwt));
    }

    @Operation(summary = "Agregar producto (descuenta stock)")
    @PostMapping("/items")
    public CarritoResponse agregar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ItemRequest req) {
        return service.agregar(uid(jwt), req.productoId(), req.cantidad());
    }

    @Operation(summary = "Cambiar la cantidad de un producto del carrito")
    @PutMapping("/items/{productoId}")
    public CarritoResponse actualizar(@AuthenticationPrincipal Jwt jwt,
                                      @PathVariable Long productoId,
                                      @Valid @RequestBody CantidadRequest req) {
        return service.actualizar(uid(jwt), productoId, req.cantidad());
    }

    @Operation(summary = "Quitar un producto del carrito (repone stock)")
    @DeleteMapping("/items/{productoId}")
    public CarritoResponse quitar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long productoId) {
        return service.quitar(uid(jwt), productoId);
    }

    @Operation(summary = "Vaciar el carrito (repone stock)")
    @DeleteMapping
    public CarritoResponse vaciar(@AuthenticationPrincipal Jwt jwt) {
        return service.vaciar(uid(jwt));
    }

    @Operation(summary = "Confirmar compra")
    @PostMapping("/confirmar")
    public CarritoResponse confirmar(@AuthenticationPrincipal Jwt jwt) {
        return service.confirmar(uid(jwt));
    }

    private Long uid(Jwt jwt) {
        Object uid = jwt.getClaim("uid");
        if (uid instanceof Number n) return n.longValue();
        throw new ApiException(HttpStatus.UNAUTHORIZED, "El token no contiene el claim 'uid'");
    }
}