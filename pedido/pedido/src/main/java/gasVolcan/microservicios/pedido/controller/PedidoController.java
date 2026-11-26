package gasVolcan.microservicios.pedido.controller;

import gasVolcan.microservicios.pedido.dto.PedidoDtos.*;
import gasVolcan.microservicios.pedido.model.Pedido;
import gasVolcan.microservicios.pedido.service.PedidoService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping("/pagar")
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido pagar(
            @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
            @RequestBody PagarRequest req) {
        return service.procesarPago(jwt, authHeader, req);
    }

    @GetMapping("/mios")
    public List<Pedido> misPedidos(@AuthenticationPrincipal Jwt jwt) {
        return service.listarPorUsuario(jwt);
    }

    @GetMapping("/repartidor")
    public List<Pedido> pedidosRepartidor(@AuthenticationPrincipal Jwt jwt) {
        return service.listarPorRepartidor(jwt);
    }

    @GetMapping
    public List<Pedido> todos() {
        return service.listarTodos();
    }

    @PatchMapping("/{id}/asignar")
    public Pedido asignar(@PathVariable Long id, @RequestBody AsignarRequest req) {
        return service.asignarRepartidor(id, req);
    }

    @PatchMapping("/{id}/estado")
    public Pedido cambiarEstado(@PathVariable Long id, @RequestBody EstadoRequest req) {
        return service.cambiarEstado(id, req);
    }
}