
package co.boleteriacentral.boleteria_api.dto;
import co.boleteriacentral.boleteria_api.model.Rol;
import co.boleteriacentral.boleteria_api.model.Usuario;

public record UsuarioResponse(Long id, String nombre, String correo, Rol rol) {

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.getRol());
    }
}
