package com.pedrop.biblioteca.reserva;

import jakarta.validation.constraints.NotNull;

public record ReservaRequest(
    @NotNull Long usuarioId,
    @NotNull Long livroId
) {
    
}
