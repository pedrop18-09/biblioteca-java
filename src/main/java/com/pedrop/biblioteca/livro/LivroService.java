package com.pedrop.biblioteca.livro;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pedrop.biblioteca.errors.RecursoNaoEncontradoException;
import com.pedrop.biblioteca.errors.RegraDeNegocioException;

@Service
@Transactional(readOnly = true)
public class LivroService {
    private final LivroRepository repository;

    LivroService(LivroRepository repository){
        this.repository =  repository;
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

        Livro livroAlterado = repository.save(livro);
        return LivroResponse.de(livroAlterado);
    }
    @Transactional
    public void deletar(Long id){
        buscarEntidade(id);
        repository.deleteById(id);
    }
    private Livro buscarEntidade(Long id){
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado"));
    }
}
