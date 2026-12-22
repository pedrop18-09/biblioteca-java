package com.pedrop.biblioteca.reserva;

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

import com.pedrop.biblioteca.emprestimo.EmprestimoResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/reservas")

public class ReservaController {
    private final ReservaService service;
    ReservaController(ReservaService service){
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse criar(@Valid @RequestBody ReservaRequest dados){
        return service.criar(dados);
    }

    @GetMapping("/{id}")
    public ReservaResponse buscarPorId(@PathVariable Long id){
        return service.buscarPorId(id);
    }

    @GetMapping
    public List<ReservaResponse> listar(){
        return service.listar();
    }

    @PostMapping("/{id}/retirada")
    @ResponseStatus(HttpStatus.CREATED)
    public EmprestimoResponse retirar(@PathVariable Long id){
        return service.retirar(id);
    }

    @PatchMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable Long id){
        service.cancelar(id);
    }

    @GetMapping("/minhas")
    public List<ReservaResponse> listarMinhas(){
        return service.listarMinhas();
    }
}
