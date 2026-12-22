package com.pedrop.biblioteca.auth;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pedrop.biblioteca.config.TokenService;
import com.pedrop.biblioteca.errors.CredenciaisInvalidasException;
import com.pedrop.biblioteca.errors.RegraDeNegocioException;
import com.pedrop.biblioteca.usuario.Usuario;
import com.pedrop.biblioteca.usuario.UsuarioRepository;
import com.pedrop.biblioteca.usuario.UsuarioResponse;

@Service
@Transactional(readOnly = true)
public class AuthService {
    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository repository, PasswordEncoder passwordEncoder, TokenService tokenService){
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest dados){
        String email = dados.email().trim().toLowerCase();

        if(repository.existsByEmail(email)){
            throw new RegraDeNegocioException("E-mail já cadastrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dados.nome());
        usuario.setEmail(email);
        usuario.setSenhaHash(passwordEncoder.encode(dados.senha()));
        
        return UsuarioResponse.de(repository.save(usuario));
    }

    public LoginResponse login(LoginRequest dados){
        String email = dados.email().trim().toLowerCase();

        Usuario usuario = repository.findByEmail(email)
                .orElseThrow(() -> new CredenciaisInvalidasException("E-mail ou senha inválidos"));

        if(usuario.getSenhaHash() == null
                || !passwordEncoder.matches(dados.senha(), usuario.getSenhaHash())){
            throw new CredenciaisInvalidasException("E-mail ou senha inválidos");
        }

        if(!usuario.isAtivo()){
            throw new CredenciaisInvalidasException("E-mail ou senha inválidos");
        }

        return new LoginResponse(tokenService.gerar(usuario), usuario.getTipo());
    }
}
