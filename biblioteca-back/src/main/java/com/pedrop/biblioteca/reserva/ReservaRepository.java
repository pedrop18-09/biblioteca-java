package com.pedrop.biblioteca.reserva;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    boolean existsByUsuarioIdAndLivroIdAndStatusIn(Long usuarioId, Long livroId, List<StatusReserva> status);
    Optional<Reserva> findFirstByLivroIdAndStatusOrderByDataReservaAsc(Long livroId, StatusReserva status);
    List<Reserva> findByStatusAndDataLimiteRetiradaBefore(StatusReserva status, LocalDate hoje);
    List<Reserva> findByUsuarioId(Long usuarioId);
}
