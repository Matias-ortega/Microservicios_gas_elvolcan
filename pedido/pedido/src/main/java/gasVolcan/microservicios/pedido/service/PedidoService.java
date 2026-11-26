package gasVolcan.microservicios.pedido.service;

import gasVolcan.microservicios.pedido.dto.PedidoDtos.*;
import gasVolcan.microservicios.pedido.model.Pedido;
import gasVolcan.microservicios.pedido.model.PedidoItem;
import gasVolcan.microservicios.pedido.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository repo;
    private final RestClient restClient;

    public PedidoService(PedidoRepository repo, @Value("${carrito.url}") String carritoUrl) {
        this.repo = repo;
        this.restClient = RestClient.builder().baseUrl(carritoUrl).build();
    }

    @Transactional
    public Pedido procesarPago(Jwt jwt, String authHeader, PagarRequest req) {
        if (req.direccion() == null || req.direccion().trim().length() < 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dirección inválida");
        }

        CarritoDto carrito = restClient.get()
                .uri("/api/carrito")
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
                .body(CarritoDto.class);

        if (carrito == null || carrito.items() == null || carrito.items().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El carrito está vacío");
        }

        Pedido pedido = new Pedido();
        pedido.setUsuarioId(jwt.getClaim("uid"));
        pedido.setCliente(req.cliente() != null && !req.cliente().isBlank() ? req.cliente() : "Cliente");
        pedido.setEmail(req.email() != null && !req.email().isBlank() ? req.email() : jwt.getSubject());
        pedido.setDireccion(req.direccion().trim());

        String limpia = req.tarjeta() != null ? req.tarjeta().replaceAll("\\s+", "") : "0000";
        pedido.setUltimosDigitos(limpia.length() >= 4 ? limpia.substring(limpia.length() - 4) : "0000");
        pedido.setTotal(carrito.total());
        pedido.setEstado("pendiente");
        pedido.setFecha(LocalDateTime.now());

        for (CarritoItemDto item : carrito.items()) {
            PedidoItem pi = new PedidoItem();
            pi.setProductoId(item.productoId());
            pi.setTitulo(item.nombre());
            pi.setPrecio(item.precio());
            pi.setCantidad(item.cantidad());
            pedido.agregarItem(pi);
        }

        Pedido guardado = repo.save(pedido);

        restClient.delete()
                .uri("/api/carrito")
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
                .toBodilessEntity();

        return guardado;
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPorUsuario(Jwt jwt) {
        return repo.findByUsuarioIdOrderByIdDesc(jwt.getClaim("uid"));
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPorRepartidor(Jwt jwt) {
        return repo.findByRepartidorOrderByIdDesc(jwt.getSubject());
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarTodos() {
        return repo.findAllByOrderByIdDesc();
    }

    @Transactional
    public Pedido asignarRepartidor(Long id, AsignarRequest req) {
        Pedido p = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
        if (req.repartidor() == null || req.repartidor().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar un repartidor");
        }
        p.setRepartidor(req.repartidor().trim());
        p.setEstado("asignado");
        return repo.save(p);
    }

    @Transactional
    public Pedido cambiarEstado(Long id, EstadoRequest req) {
        Pedido p = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
        if (req.estado() != null && !req.estado().isBlank()) {
            p.setEstado(req.estado());
        }
        return repo.save(p);
    }
}