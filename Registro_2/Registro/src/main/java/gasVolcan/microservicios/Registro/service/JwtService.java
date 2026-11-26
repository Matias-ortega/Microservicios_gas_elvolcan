package gasVolcan.microservicios.Registro.service;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import gasVolcan.microservicios.Registro.dto.TokenResponse;
import gasVolcan.microservicios.Registro.model.registro;

@Service
public class JwtService {

    private final JwtEncoder encoder;

    @Value("${jwt.expiracion-segundos:3600}")
    private long expiracionSegundos;

    public JwtService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public TokenResponse generar(registro usuario) {
        Instant ahora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(usuario.getCorreo())
                .claim("uid", usuario.getId())
                .claim("roles", List.of(usuario.getRol().name()))
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(expiracionSegundos))
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new TokenResponse(token, "Bearer", expiracionSegundos);
    }
}