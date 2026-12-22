package com.pedrop.biblioteca.reserva;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class TarefaDeReservasExpiradas {
    private final ReservaService service;
    TarefaDeReservasExpiradas(ReservaService service){
        this.service = service;
    }

    @Scheduled(cron = "0 30 1 * * *", zone = "America/Sao_Paulo")

    public void executar(){
        int quantidade = service.expirarVencidas();
        log.info("Reservas expiradas: {}", quantidade);
    } 
}
