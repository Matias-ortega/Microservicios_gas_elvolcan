package gasVolcan.microservicios.Registro.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import gasVolcan.microservicios.Registro.model.registro;


public interface RegistroRepository extends JpaRepository<registro, Long> {

    Optional<registro> findByCorreo(String correo);

    boolean existsByCorreo(String correo);
}