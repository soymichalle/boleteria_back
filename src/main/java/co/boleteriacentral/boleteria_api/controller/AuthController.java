package co.boleteriacentral.boleteria_api.controller;

import co.boleteriacentral.boleteria_api.dto.LoginRequest;
import co.boleteriacentral.boleteria_api.dto.RegistroRequest;
import co.boleteriacentral.boleteria_api.dto.TokenResponse;
import co.boleteriacentral.boleteria_api.dto.UsuarioResponse;
import co.boleteriacentral.boleteria_api.model.Usuario;
import co.boleteriacentral.boleteria_api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Cuentas", description = "Crear una cuenta e iniciar sesión")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @Operation(summary = "Crea una cuenta de cliente")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        Usuario creado = authService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.desde(creado));
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión y devuelve un token")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);
        return ResponseEntity.ok(new TokenResponse(token));
    }
}