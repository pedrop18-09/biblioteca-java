package com.pedrop.biblioteca.usuario;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String email;
    @Enumerated(EnumType.STRING)
    private TipoUsuario tipo = TipoUsuario.LEITOR;
    private boolean ativo = true;

    @Column(name = "senha_hash")
    String senhaHash;
}
