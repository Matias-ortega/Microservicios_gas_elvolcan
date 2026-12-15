package gasVolcan.microservicios.mensajes.controller;

import gasVolcan.microservicios.mensajes.dto.CrearMensajeRequest;
import gasVolcan.microservicios.mensajes.dto.MensajeResponse;
import gasVolcan.microservicios.mensajes.dto.ResponderMensajeRequest;
import gasVolcan.microservicios.mensajes.exception.ApiException;
import gasVolcan.microservicios.mensajes.service.MensajeService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mensajes")
@RequiredArgsConstructor
public class MensajeController {

    private final MensajeService service;

    @Operation(summary = "Enviar un nuevo mensaje al administrador (Cliente)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MensajeResponse crear(@AuthenticationPrincipal Jwt jwt,
                                 @Valid @RequestBody CrearMensajeRequest req) {
        return service.crear(uid(jwt), email(jwt), req);
    }

    @Operation(summary = "Ver mis mensajes enviados y sus respuestas (Cliente)")
    @GetMapping("/mios")
    public List<MensajeResponse> misMensajes(@AuthenticationPrincipal Jwt jwt) {
        return service.listarMios(uid(jwt));
    }

    @Operation(summary = "Listar todos los mensajes de clientes (Solo ADMIN)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<MensajeResponse> listarTodos() {
        return service.listarTodos();
    }

    @Operation(summary = "Responder un mensaje de cliente (Solo ADMIN)")
    @PatchMapping("/{id}/responder")
    @PreAuthorize("hasRole('ADMIN')")
    public MensajeResponse responder(@PathVariable Long id,
                                     @Valid @RequestBody ResponderMensajeRequest req) {
        return service.responder(id, req);
    }

    @Operation(summary = "Eliminar un mensaje (Solo ADMIN)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }

    private Long uid(Jwt jwt) {
        Object uid = jwt.getClaim("uid");
        if (uid instanceof Number n) return n.longValue();
        throw new ApiException(HttpStatus.UNAUTHORIZED, "El token no contiene el claim 'uid'");
    }

    private String email(Jwt jwt) {
        String sub = jwt.getSubject();
        if (sub != null && !sub.isBlank()) return sub;
        throw new ApiException(HttpStatus.UNAUTHORIZED, "El token no contiene el correo (sub)");
    }
}