package co.boleteriacentral.boleteria_api.service;

import co.boleteriacentral.boleteria_api.dto.LoginRequest;
import co.boleteriacentral.boleteria_api.dto.RegistroRequest;
import co.boleteriacentral.boleteria_api.exception.CredencialesInvalidasException;
import co.boleteriacentral.boleteria_api.exception.RecursoNoEncontradoException;
import co.boleteriacentral.boleteria_api.exception.ReglaDeNegocioException;
import co.boleteriacentral.boleteria_api.model.Rol;
import co.boleteriacentral.boleteria_api.model.Usuario;
import co.boleteriacentral.boleteria_api.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public Usuario registrar(RegistroRequest request) {
        if (usuarioRepository.existsByCorreo(request.correo())) {
            throw new ReglaDeNegocioException("Ya existe una cuenta con el correo " + request.correo());
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre());
        usuario.setCorreo(request.correo());
        usuario.setContrasena(passwordEncoder.encode(request.contrasena()));
        usuario.setRol(Rol.CLIENTE);
        return usuarioRepository.save(usuario);
    }

    public String login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByCorreo(request.correo())
                .orElseThrow(() -> new CredencialesInvalidasException());
        if (!passwordEncoder.matches(request.contrasena(), usuario.getContrasena())) {
            throw new CredencialesInvalidasException();
        }
        return tokenService.generar(usuario);
    }

    public Usuario buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una cuenta con el correo " + correo));
    }
}