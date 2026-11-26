package gasVolcan.microservicios.Registro.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import gasVolcan.microservicios.Registro.dto.LoginRequest;
import gasVolcan.microservicios.Registro.dto.TokenResponse;
import gasVolcan.microservicios.Registro.model.registro;
import gasVolcan.microservicios.Registro.repository.RegistroRepository;

@Service
public class AuthService {

    private final RegistroRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(RegistroRepository repository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public TokenResponse login(LoginRequest request) {
        if (request == null || request.correo() == null || request.contraseña() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Correo y contraseña son obligatorios");
        }


        registro usuario = repository.findByCorreo(request.correo().trim().toLowerCase())
                .filter(u -> passwordEncoder.matches(request.contraseña(), u.getContraseña()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));

        return jwtService.generar(usuario);
    }
}