package com.pedrop.biblioteca.exemplar;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pedrop.biblioteca.errors.RecursoNaoEncontradoException;
import com.pedrop.biblioteca.errors.RegraDeNegocioException;
import com.pedrop.biblioteca.livro.LivroRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ExemplarService {
    private final LivroRepository livroRepository;
    private final ExemplarRepository exemplarRepository;

    ExemplarService(LivroRepository livroRepository, ExemplarRepository exemplarRepository){
        this.livroRepository = livroRepository;
        this.exemplarRepository = exemplarRepository;
    }

    @Transactional
    public ExemplarResponse criar(Long livroId, ExemplarRequest dados){
        var livro = livroRepository.findById(livroId).orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado"));
        if (exemplarRepository.existsByCodigoTombo(dados.codigoTombo())){
            throw new RegraDeNegocioException("Código de tombo já cadastrado");
        }

        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setCodigoTombo(dados.codigoTombo());
        
        Exemplar salvo = exemplarRepository.save(exemplar);
        return ExemplarResponse.de(salvo);
    }

    public List<ExemplarResponse> listarPorLivro(Long livroId){
        livroRepository.findById(livroId).orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado"));

        return exemplarRepository.findByLivroId(livroId).stream().map(ExemplarResponse::de).toList();
    }

    public ExemplarResponse buscarPorId(Long id){
        Exemplar exemplar = exemplarRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Exemplar não encontrado"));
        return ExemplarResponse.de(exemplar);
    }

    @Transactional
    public void deletar(Long id){
        exemplarRepository.existsById(id);
        exemplarRepository.deleteById(id);
    }
}
