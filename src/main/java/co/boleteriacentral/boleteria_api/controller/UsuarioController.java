package co.boleteriacentral.boleteria_api.controller;
import co.boleteriacentral.boleteria_api.dto.UsuarioResponse;
import co.boleteriacentral.boleteria_api.model.Usuario;
import co.boleteriacentral.boleteria_api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api/usuarios")

@Tag(name = "Cuentas")
public class UsuarioController {
    private final AuthService authService;
    public UsuarioController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/yo")
    @Operation(summary = "Devuelve la cuenta dueña del token")

    public ResponseEntity<UsuarioResponse> yo(@AuthenticationPrincipal Jwt token) {

        Usuario usuario = authService.buscarPorCorreo(token.getSubject());
        return ResponseEntity.ok(UsuarioResponse.desde(usuario));
    }
}
