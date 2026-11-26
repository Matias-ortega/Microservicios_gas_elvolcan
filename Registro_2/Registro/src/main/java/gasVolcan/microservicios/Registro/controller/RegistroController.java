package gasVolcan.microservicios.Registro.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import gasVolcan.microservicios.Registro.dto.RolRequest;
import gasVolcan.microservicios.Registro.model.registro;
import gasVolcan.microservicios.Registro.service.RegistroService;

@RestController
@RequestMapping("/api/registro")
public class RegistroController {

    private final RegistroService service;

    public RegistroController(RegistroService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<registro> registrar(@RequestBody registro usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(usuario));
    }

  
    @GetMapping
    public ResponseEntity<List<registro>> listar() {
        return ResponseEntity.ok(service.listar());
    }

  
    @GetMapping("/{id}")
    public ResponseEntity<registro> buscarPorId(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        verificarAcceso(id, jwt);
        return ResponseEntity.ok(service.buscarPorId(id));
    }

  
    @PutMapping("/{id}")
    public ResponseEntity<registro> actualizar(@PathVariable Long id, @RequestBody registro usuario,
            @AuthenticationPrincipal Jwt jwt) {
        verificarAcceso(id, jwt);
        return ResponseEntity.ok(service.actualizar(id, usuario));
    }

    @PutMapping("/{id}/rol")
    public ResponseEntity<registro> cambiarRol(@PathVariable Long id, @RequestBody RolRequest request) {
        return ResponseEntity.ok(service.cambiarRol(id, request.rol()));
    }

  
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private void verificarAcceso(Long id, Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        boolean esAdmin = roles != null && roles.contains("ADMIN");

        Number uid = jwt.getClaim("uid");
        boolean esPropio = uid != null && uid.longValue() == id;

        if (!esAdmin && !esPropio) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso para acceder a este usuario");
        }
    }
}