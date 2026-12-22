package com.pedrop.biblioteca.emprestimo;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {
    private final EmprestimoService service;
    EmprestimoController(EmprestimoService service){
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmprestimoResponse criar(@Valid @RequestBody EmprestimoRequest dados){
        return service.criar(dados);
    }

    @GetMapping("/{id}")
    public EmprestimoResponse buscarPorId(@PathVariable Long id){
        return service.buscarPorId(id);
    }

    @GetMapping
    public List<EmprestimoResponse> listar(){
        return service.listar();
    }

    @PatchMapping("/{id}/devolucao")
    public EmprestimoResponse devolver(@PathVariable Long id){
        return service.devolver(id);
    }

    @GetMapping("/atrasados")
    public List<EmprestimoResponse> listarAtrasados(){
        return service.listarAtrasados();
    }

    @GetMapping("/meus")
    public List<EmprestimoResponse> listarMeus(){
        return service.listarMeus();
    }
}
