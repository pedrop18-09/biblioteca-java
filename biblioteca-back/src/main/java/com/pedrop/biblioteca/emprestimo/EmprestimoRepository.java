package com.pedrop.biblioteca.emprestimo;


import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {
    List<Emprestimo> findByStatusAndDataPrevistaDevolucaoBefore(StatusEmprestimo status, LocalDate dataPrevistaDevolucao);
    Long countByUsuarioIdAndStatusNot(Long usuarioId, StatusEmprestimo status);
    List<Emprestimo> findByStatus(StatusEmprestimo status);
    List<Emprestimo> findByUsuarioId(Long usuarioId);
}
