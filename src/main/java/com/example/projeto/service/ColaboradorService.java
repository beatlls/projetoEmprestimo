package com.example.projeto.service;

import com.example.projeto.exception.ConflitoException;
import com.example.projeto.exception.NaoEncontradoException;
import com.example.projeto.model.Colaborador;
import com.example.projeto.repository.ColaboradorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ColaboradorService {
    private final ColaboradorRepository repository;

    public ColaboradorService(ColaboradorRepository repository) {
        this.repository = repository;
    }

    public List<Colaborador> listar() {
        return repository.findAll();
    }

    public Colaborador buscar(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new NaoEncontradoException("O ID não existe. Tente novamente."));
    }

    public Colaborador cadastrar(Colaborador colaborador) {
        if (repository.existsByEmail(colaborador.getEmail())) {
            throw new ConflitoException("E-mail já cadastrado.");
        }
        return repository.save(colaborador);
    }
}
