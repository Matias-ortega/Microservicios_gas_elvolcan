package gasVolcan.microservicios.Registro.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import gasVolcan.microservicios.Registro.model.Rol;
import gasVolcan.microservicios.Registro.model.registro;
import gasVolcan.microservicios.Registro.repository.RegistroRepository;


@Component
public class AdminInicializador implements CommandLineRunner {

    private final RegistroRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.correo:}")
    private String correo;

    @Value("${admin.password:}")
    private String password;

    public AdminInicializador(RegistroRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (correo.isBlank() || password.isBlank() || repository.existsByCorreo(correo.toLowerCase())) {
            return;
        }
        registro admin = new registro();
        admin.setNombreCompleto("Administrador");
        admin.setCorreo(correo.toLowerCase());
        admin.setContraseña(passwordEncoder.encode(password));
        admin.setRol(Rol.ADMIN);
        repository.save(admin);
    }
}
