package com.pedrop.biblioteca.config;


import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.pedrop.biblioteca.usuario.Usuario;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;

@Service
public class TokenService {
    private JwtEncoder encoder;
    private @Value("${jwt.issuer}") String issuer;
    private @Value("${jwt.expiracao-minutos}") long expiracaoMinutos;

    public TokenService(JwtEncoder encoder){
        this.encoder = encoder;
    }
    
    public String gerar(Usuario usuario){
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
        .issuer(issuer)
        .issuedAt(agora)
        .expiresAt(agora.plus(expiracaoMinutos, ChronoUnit.MINUTES))
        .subject(usuario.getId().toString())
        .claim("roles", List.of(usuario.getTipo().name()))
        .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
