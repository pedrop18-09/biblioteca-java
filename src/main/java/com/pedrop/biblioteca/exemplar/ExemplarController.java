package com.pedrop.biblioteca.exemplar;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
public class ExemplarController {
    private final ExemplarService service;

    ExemplarController(ExemplarService service){
        this.service = service;
    }

    @PostMapping("/livros/{livroId}/exemplares")
    @ResponseStatus(HttpStatus.CREATED)
    public ExemplarResponse criar(@PathVariable Long livroId, @Valid @RequestBody ExemplarRequest dados){
        return service.criar(livroId, dados);
    }

    @GetMapping("/livros/{livroId}/exemplares")
    public List<ExemplarResponse> listarPorLivro(@PathVariable Long livroId){
        return service.listarPorLivro(livroId);
    }

    @GetMapping("/exemplares/{id}")
    public ExemplarResponse buscarPorId(@PathVariable Long id){
        return service.buscarPorId(id);
    }

    @DeleteMapping("/exemplares/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id){
        service.deletar(id);
    }
}
