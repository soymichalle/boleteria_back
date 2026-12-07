package co.boleteriacentral.boleteria_api.controller;

import co.boleteriacentral.boleteria_api.dto.BoletaResponse;
import co.boleteriacentral.boleteria_api.dto.CompraRequest;
import co.boleteriacentral.boleteria_api.model.Boleta;
import co.boleteriacentral.boleteria_api.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/boletas")
@Tag(name = "Boletas", description = "Comprar, consultar y validar boletas en la entrada")
public class BoletaController {

    private final BoletaService boletaService;

    public BoletaController(BoletaService boletaService) {
        this.boletaService = boletaService;
    }

    @PostMapping
    @Operation(summary = "Compra una boleta a nombre de quien tiene la sesión iniciada (CLIENTE)")
    public ResponseEntity<BoletaResponse> comprar(@Valid @RequestBody CompraRequest request,
                                                  @AuthenticationPrincipal Jwt token) {
        Boleta boleta = boletaService.comprar(request, token.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(BoletaResponse.desde(boleta));
    }

    @GetMapping
    @Operation(summary = "Lista las boletas de quien tiene la sesión iniciada (CLIENTE)")
    public ResponseEntity<List<BoletaResponse>> misBoletas(@AuthenticationPrincipal Jwt token) {
        List<BoletaResponse> boletas = boletaService.boletasDe(token.getSubject()).stream()
                .map(BoletaResponse::desde)
                .toList();
        return ResponseEntity.ok(boletas);
    }

    @PostMapping("/{codigo}/validar")
    @Operation(summary = "Valida una boleta en la entrada del evento, solo sirve una vez (TAQUILLA)")
    public ResponseEntity<BoletaResponse> validar(@PathVariable String codigo) {
        return ResponseEntity.ok(BoletaResponse.desde(boletaService.validar(codigo)));
    }
}
