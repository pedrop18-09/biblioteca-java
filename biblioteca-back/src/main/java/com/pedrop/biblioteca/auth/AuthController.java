package com.pedrop.biblioteca.auth;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pedrop.biblioteca.usuario.UsuarioResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService service;
    
    AuthController(AuthService service){
        this.service = service;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest dados){
        return  service.registrar(dados);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest dados){
        return service.login(dados);
    }
}
