package com.pedrop.biblioteca.reserva;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.pedrop.biblioteca.exemplar.Exemplar;
import com.pedrop.biblioteca.exemplar.StatusExemplar;

@Component
public class FilaDeReservas {
    private static int PRAZO_RETIRADA_DIAS = 3;
    private final ReservaRepository repository;
    FilaDeReservas(ReservaRepository repository){
        this.repository = repository;
    } 

    public void liberar(Exemplar exemplar, LocalDate hoje){
        Optional<Reserva> proxima = repository
                .findFirstByLivroIdAndStatusOrderByDataReservaAsc(exemplar.getLivro().getId(), StatusReserva.NA_FILA);

        if(proxima.isPresent()){
            Reserva reserva = proxima.get();
            reserva.setStatus(StatusReserva.PRONTA);
            reserva.setExemplar(exemplar);
            reserva.setDataLimiteRetirada(hoje.plusDays(PRAZO_RETIRADA_DIAS));
            exemplar.setStatus(StatusExemplar.RESERVADO);
        } else {
            exemplar.setStatus(StatusExemplar.DISPONIVEL);
        }
    }
}
