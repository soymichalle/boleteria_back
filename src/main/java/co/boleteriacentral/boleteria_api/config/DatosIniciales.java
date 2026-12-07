package co.boleteriacentral.boleteria_api.config;

import co.boleteriacentral.boleteria_api.model.Rol;
import co.boleteriacentral.boleteria_api.model.Usuario;
import co.boleteriacentral.boleteria_api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

// El registro solo crea clientes. El personal (ADMIN y TAQUILLA) se crea aquí, al arrancar,
// si todavía no existe.
@Configuration
public class DatosIniciales {

    @Bean
    public CommandLineRunner crearPersonal(UsuarioRepository usuarioRepository,
                                           PasswordEncoder passwordEncoder,
                                           @Value("${semilla.admin.correo}") String correoAdmin,
                                           @Value("${semilla.admin.contrasena}") String contrasenaAdmin,
                                           @Value("${semilla.taquilla.correo}") String correoTaquilla,
                                           @Value("${semilla.taquilla.contrasena}") String contrasenaTaquilla) {
        return args -> {
            crearSiNoExiste(usuarioRepository, passwordEncoder, "Administrador", correoAdmin, contrasenaAdmin, Rol.ADMIN);
            crearSiNoExiste(usuarioRepository, passwordEncoder, "Taquilla", correoTaquilla, contrasenaTaquilla, Rol.TAQUILLA);
        };
    }

    private void crearSiNoExiste(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                                 String nombre, String correo, String contrasena, Rol rol) {
        if (usuarioRepository.existsByCorreo(correo)) {
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(contrasena));
        usuario.setRol(rol);
        usuarioRepository.save(usuario);
    }
}
