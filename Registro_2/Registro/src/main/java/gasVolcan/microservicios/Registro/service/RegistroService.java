package gasVolcan.microservicios.Registro.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import gasVolcan.microservicios.Registro.model.Rol;
import gasVolcan.microservicios.Registro.model.registro;
import gasVolcan.microservicios.Registro.repository.RegistroRepository;

@Service
@Transactional
public class RegistroService {

    private final RegistroRepository repository;
    private final PasswordEncoder passwordEncoder;

    public RegistroService(RegistroRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<registro> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public registro buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado con id " + id));
    }

    public registro registrar(registro usuario) {
        validar(usuario);
        String correo = usuario.getCorreo().trim().toLowerCase();

        if (repository.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        usuario.setId(null);
        usuario.setCorreo(correo);
        usuario.setContraseña(passwordEncoder.encode(usuario.getContraseña()));
        usuario.setRol(Rol.USER); 
        return repository.save(usuario);
    }

    public registro actualizar(Long id, registro datos) {
        registro existente = buscarPorId(id);
        validar(datos);
        String correo = datos.getCorreo().trim().toLowerCase();

        if (!existente.getCorreo().equals(correo) && repository.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        existente.setNombreCompleto(datos.getNombreCompleto());
        existente.setCorreo(correo);
        existente.setContraseña(passwordEncoder.encode(datos.getContraseña()));
        return repository.save(existente); 
    }

    public registro cambiarRol(Long id, String rol) {
        Rol nuevoRol;
        try {
            nuevoRol = Rol.valueOf(rol.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Rol inválido. Valores permitidos: " + Arrays.toString(Rol.values()));
        }
        registro existente = buscarPorId(id);
        existente.setRol(nuevoRol);
        return repository.save(existente);
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Usuario no encontrado con id " + id);
        }
        repository.deleteById(id);
    }

    private void validar(registro u) {
        if (u.getNombreCompleto() == null || u.getNombreCompleto().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre completo es obligatorio");
        }
        if (u.getCorreo() == null || !u.getCorreo().trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo no es válido");
        }
        if (u.getContraseña() == null || u.getContraseña().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos 8 caracteres");
        }
    }
}