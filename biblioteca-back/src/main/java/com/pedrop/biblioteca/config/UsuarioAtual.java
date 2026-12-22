package com.pedrop.biblioteca.config;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class UsuarioAtual {
    private JwtAuthenticationToken autenticacao(){
        return (JwtAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
    }

    public Long id(){
        return Long.valueOf(autenticacao().getToken().getSubject());
    }

    public boolean ehBibliotecario(){
        return autenticacao().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_BIBLIOTECARIO"));
    }
}
