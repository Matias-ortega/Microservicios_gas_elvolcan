package gasVolcan.microservicios.mensajes.dto;

import gasVolcan.microservicios.mensajes.model.Mensaje;

import java.time.LocalDateTime;

public record MensajeResponse(
        Long id,
        Long usuarioId,
        String usuarioEmail,
        String titulo,
        String body,
        String respuesta,
        String estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaRespuesta
) {
    public static MensajeResponse fromEntity(Mensaje m) {
        return new MensajeResponse(
                m.getId(),
                m.getUsuarioId(),
                m.getUsuarioEmail(),
                m.getTitulo(),
                m.getBody(),
                m.getRespuesta(),
                m.getEstado(),
                m.getFechaCreacion(),
                m.getFechaRespuesta()
        );
    }
}