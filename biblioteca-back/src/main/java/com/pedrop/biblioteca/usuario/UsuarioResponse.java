package com.pedrop.biblioteca.usuario;

public record UsuarioResponse(
    Long id,
    String nome,
    String email,
    TipoUsuario tipo,
    boolean ativo
) {
    public static UsuarioResponse de(Usuario usuario){
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getTipo(), usuario.isAtivo());
    }
}
