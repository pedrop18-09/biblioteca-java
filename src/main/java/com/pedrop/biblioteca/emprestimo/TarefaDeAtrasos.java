package com.pedrop.biblioteca.emprestimo;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class TarefaDeAtrasos {
    private final EmprestimoService service;
    
    TarefaDeAtrasos(EmprestimoService service){
        this.service = service;
    }
    
    @Scheduled(cron = "0 0 1 * * *", zone = "America/Sao_Paulo")
    public void executar(){
        int quantidade = service.marcarAtrasados();
        log.info("Empréstimos marcados como atrasados: {}", quantidade);
    }
}
