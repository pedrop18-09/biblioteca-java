package com.pedrop.biblioteca.emprestimo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmprestimoResponse(
    Long id,
    Long usuarioId,
    Long exemplarId,
    LocalDate dataEmprestimo,
    LocalDate dataPrevistaDevolucao,
    LocalDate dataDevolucao,
    StatusEmprestimo status,
    BigDecimal multa
) {
    public static EmprestimoResponse de(Emprestimo emprestimo){
        return  new EmprestimoResponse(emprestimo.getId(), emprestimo.getUsuario().getId(), emprestimo.getExemplar().getId(), emprestimo.getDataEmprestimo(), emprestimo.getDataPrevistaDevolucao(), emprestimo.getDataDevolucao(), emprestimo.getStatus(), emprestimo.getMulta());
    }
}
