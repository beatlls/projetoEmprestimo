package com.example.projeto.controller;

import com.example.projeto.dto.EmprestimoRequest;
import com.example.projeto.dto.EmprestimoResponse;
import com.example.projeto.service.EmprestimoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {
    private final EmprestimoService service;

    public EmprestimoController(EmprestimoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmprestimoResponse emprestar(@Valid @RequestBody EmprestimoRequest pedido) {
        return service.emprestar(pedido);
    }

    @GetMapping
    public List<EmprestimoResponse> listar(@RequestParam(required = false) Boolean atrasados) {
        return service.listar(atrasados);
    }

    @GetMapping("/{id}")
    public EmprestimoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PutMapping("/{id}/devolucao")
    public EmprestimoResponse devolver(@PathVariable Long id) {
        return service.devolver(id);
    }
}
