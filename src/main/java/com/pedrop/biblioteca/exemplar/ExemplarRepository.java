package com.pedrop.biblioteca.exemplar;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ExemplarRepository extends JpaRepository<Exemplar, Long> {

    boolean existsByCodigoTombo(String codigoTombo);
    List<Exemplar> findByLivroId(Long id);
    boolean existsByLivroId(Long livroId);
    boolean existsByLivroIdAndStatus(Long livroId, StatusExemplar status);
}
