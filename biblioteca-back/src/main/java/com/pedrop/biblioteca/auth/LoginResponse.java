package com.pedrop.biblioteca.auth;

import com.pedrop.biblioteca.usuario.TipoUsuario;


public record LoginResponse(
    String token,
    TipoUsuario tipo
){
    
}
