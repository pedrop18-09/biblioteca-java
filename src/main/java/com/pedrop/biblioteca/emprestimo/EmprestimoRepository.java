package com.pedrop.biblioteca.emprestimo;


import org.springframework.data.jpa.repository.JpaRepository;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    Long countByUsuarioIdAndStatus(Long usuarioId, StatusEmprestimo status);
}
