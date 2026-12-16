package com.pedrop.biblioteca.livro;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pedrop.biblioteca.errors.RecursoNaoEncontradoException;
import com.pedrop.biblioteca.errors.RegraDeNegocioException;
import com.pedrop.biblioteca.exemplar.ExemplarRepository;
import com.pedrop.biblioteca.usuario.Usuario;

@Service
@Transactional(readOnly = true)
public class LivroService {
    private final LivroRepository repository;
    private final ExemplarRepository exemplarRepository;

    LivroService(LivroRepository repository, ExemplarRepository exemplarRepository){
        this.repository =  repository;
        this.exemplarRepository = exemplarRepository;
    }

    @Transactional
    public LivroResponse criar(LivroRequest dados){
        if (repository.existsByIsbn(dados.isbn())){
            throw new RegraDeNegocioException("ISBN já cadastrado");
        }

        Livro livro = new Livro();
        livro.setTitulo(dados.titulo());
        livro.setAutor(dados.autor());
        livro.setIsbn(dados.isbn());
        livro.setAnoPublicacao(dados.anoPublicacao());
        livro.setCategoria(dados.categoria());

        Livro salvo = repository.save(livro);
        return LivroResponse.de(salvo);
    }

    public LivroResponse buscarPorId(Long id){
        Livro livro = buscarEntidade(id);
        return LivroResponse.de(livro);
    }

    public List<LivroResponse> listar(){
        return repository.findAll().stream().map(LivroResponse::de).toList();
    }

    @Transactional
    public LivroResponse atualizar(Long id, LivroRequest dados){
        Livro livro = buscarEntidade(id);

        if (repository.existsByIsbnAndIdNot(dados.isbn(), id)){
            throw new RegraDeNegocioException("ISBN já cadastrado");
        }
        livro.setTitulo(dados.titulo());
        livro.setAutor(dados.autor());
        livro.setIsbn(dados.isbn());
        livro.setAnoPublicacao(dados.anoPublicacao());
        livro.setCategoria(dados.categoria());
        
        return LivroResponse.de(livro);
    }

    @Transactional
    public void deletar(Long id){
        buscarEntidade(id);
        
        if(exemplarRepository.existsByLivroId(id)){
            throw new RegraDeNegocioException("Não é possível remover um livro que possui exemplares");
        }

        repository.deleteById(id);
    }

    private Livro buscarEntidade(Long id){
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado"));
    }
    
}
