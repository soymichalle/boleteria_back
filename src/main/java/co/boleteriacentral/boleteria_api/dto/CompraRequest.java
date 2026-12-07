package co.boleteriacentral.boleteria_api.dto;

import jakarta.validation.constraints.NotNull;

// El comprador ya no viaja en el cuerpo: sale del token de quien hace la compra.
public record CompraRequest(
        @NotNull(message = "El evento es obligatorio")
        Long eventoId) {
}
