package com.pedrop.biblioteca.exemplar;

import com.pedrop.biblioteca.livro.Livro;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exemplar")
@Getter
@Setter
@NoArgsConstructor
public class Exemplar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livro_id")
    private Livro livro;

    @Column(name = "codigo_tombo")
    private String codigoTombo;

    @Enumerated(EnumType.STRING)
    private StatusExemplar status = StatusExemplar.DISPONIVEL;
}