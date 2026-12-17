package com.pedrop.biblioteca.reserva;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.pedrop.biblioteca.exemplar.Exemplar;
import com.pedrop.biblioteca.livro.Livro;
import com.pedrop.biblioteca.usuario.Usuario;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "reserva")
@Getter
@Setter
@NoArgsConstructor
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livro_id")
    private Livro livro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exemplar_id")
    private Exemplar exemplar;

    @Column(name = "data_reserva")
    private LocalDateTime dataReserva;

    @Column(name = "data_limite_retirada")
    private LocalDate dataLimiteRetirada;

    @Enumerated(EnumType.STRING)
    private StatusReserva status = StatusReserva.NA_FILA;
}