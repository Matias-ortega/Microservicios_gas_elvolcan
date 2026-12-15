package gasVolcan.microservicios.mensajes.repository;

import gasVolcan.microservicios.mensajes.model.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MensajeRepository extends JpaRepository<Mensaje, Long> {

    List<Mensaje> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);

    List<Mensaje> findAllByOrderByFechaCreacionDesc();
}