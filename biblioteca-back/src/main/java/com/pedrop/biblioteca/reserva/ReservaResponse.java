package com.pedrop.biblioteca.reserva;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReservaResponse(
    Long id,
    Long usuarioId,
    Long livroId,
    Long exemplarId,
    LocalDateTime dataReserva,
    LocalDate dataLimiteRetirada,
    StatusReserva status
) {
    public static ReservaResponse de(Reserva reserva){
        return new ReservaResponse(reserva.getId(), reserva.getUsuario().getId(), reserva.getLivro().getId(), reserva.getExemplar() == null ? null : reserva.getExemplar().getId(),reserva.getDataReserva(), reserva.getDataLimiteRetirada(), reserva.getStatus());
    }
}
