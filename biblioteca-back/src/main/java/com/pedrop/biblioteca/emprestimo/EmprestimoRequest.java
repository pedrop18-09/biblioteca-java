package com.pedrop.biblioteca.emprestimo;

import jakarta.validation.constraints.NotNull;

public record EmprestimoRequest(
    @NotNull Long usuarioId,
    @NotNull Long exemplarId
) {
}