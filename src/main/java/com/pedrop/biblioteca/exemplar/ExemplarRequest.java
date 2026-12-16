package com.pedrop.biblioteca.exemplar;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ExemplarRequest(
    @NotBlank @Size(max = 30) String codigoTombo
) {
}