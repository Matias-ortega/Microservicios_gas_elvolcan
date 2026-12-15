package gasVolcan.microservicios.mensajes.service;

import gasVolcan.microservicios.mensajes.dto.CrearMensajeRequest;
import gasVolcan.microservicios.mensajes.dto.MensajeResponse;
import gasVolcan.microservicios.mensajes.dto.ResponderMensajeRequest;
import gasVolcan.microservicios.mensajes.exception.ApiException;
import gasVolcan.microservicios.mensajes.model.Mensaje;
import gasVolcan.microservicios.mensajes.repository.MensajeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MensajeService {

    private final MensajeRepository repository;

    @Transactional
    public MensajeResponse crear(Long usuarioId, String usuarioEmail, CrearMensajeRequest req) {
        Mensaje mensaje = Mensaje.builder()
                .usuarioId(usuarioId)
                .usuarioEmail(usuarioEmail)
                .titulo(req.titulo().trim())
                .body(req.body().trim())
                .estado("PENDIENTE")
                .fechaCreacion(LocalDateTime.now())
                .build();

        return MensajeResponse.fromEntity(repository.save(mensaje));
    }

    @Transactional(readOnly = true)
    public List<MensajeResponse> listarMios(Long usuarioId) {
        return repository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId)
                .stream()
                .map(MensajeResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MensajeResponse> listarTodos() {
        return repository.findAllByOrderByFechaCreacionDesc()
                .stream()
                .map(MensajeResponse::fromEntity)
                .toList();
    }

    @Transactional
    public MensajeResponse responder(Long id, ResponderMensajeRequest req) {
        Mensaje mensaje = repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Mensaje no encontrado con ID: " + id));

        mensaje.setRespuesta(req.respuesta().trim());
        mensaje.setEstado("RESPONDIDO");
        mensaje.setFechaRespuesta(LocalDateTime.now());

        return MensajeResponse.fromEntity(repository.save(mensaje));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Mensaje no encontrado con ID: " + id);
        }
        repository.deleteById(id);
    }
}