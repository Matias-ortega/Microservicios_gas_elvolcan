package gasVolcan.microservicios.Registro.dto;

public record TokenResponse(String token, String tipo, long expiraEnSegundos) {
}