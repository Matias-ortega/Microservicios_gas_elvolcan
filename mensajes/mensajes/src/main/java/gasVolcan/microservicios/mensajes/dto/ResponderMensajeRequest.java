package gasVolcan.microservicios.mensajes.dto;

import jakarta.validation.constraints.NotBlank;

public record ResponderMensajeRequest(
        @NotBlank(message = "La respuesta no puede estar vacía")
        String respuesta
) {}