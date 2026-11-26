package gasVolcan.microservicios.pedido.repository;

import gasVolcan.microservicios.pedido.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioIdOrderByIdDesc(Long usuarioId);
    List<Pedido> findByRepartidorOrderByIdDesc(String repartidor);
    List<Pedido> findAllByOrderByIdDesc();
}