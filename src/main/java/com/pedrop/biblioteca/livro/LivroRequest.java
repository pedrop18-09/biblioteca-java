package com.pedrop.biblioteca.livro;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LivroRequest(
        @NotBlank @Size(max = 200) String titulo,
        @NotBlank @Size(max = 150) String autor,
        @NotBlank @Size(max = 20) String isbn,
        @Min(1000) @Max(2100) Integer anoPublicacao,
        @Size(max = 80) String categoria
) {
}

