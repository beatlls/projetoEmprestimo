package com.example.projeto.service;

import com.example.projeto.exception.ConflitoException;
import com.example.projeto.exception.NaoEncontradoException;
import com.example.projeto.model.Emprestimo;
import com.example.projeto.model.Equipamento;
import com.example.projeto.repository.ColaboradorRepository;
import com.example.projeto.repository.EmprestimoRepository;
import com.example.projeto.repository.EquipamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final EquipamentoRepository equipamentoRepository;
    private final ColaboradorRepository colaboradorRepository;

    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            EquipamentoRepository equipamentoRepository,
            ColaboradorRepository colaboradorRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.equipamentoRepository = equipamentoRepository;
        this.colaboradorRepository = colaboradorRepository;
    }

    public Emprestimo buscar(Long id) {
        return emprestimoRepository.findById(id).orElseThrow(() ->
                new NaoEncontradoException("O Id não existe. Tente novamente."));
    }

    public List<Emprestimo> listar(Boolean atrasados) {
        if (Boolean.TRUE.equals(atrasados)) {
            return emprestimoRepository.findByDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(LocalDate.now());
        }
        return emprestimoRepository.findAll();
    }

    public List<Emprestimo> listarDoColaborador(Long colaboradorId) {
        if (!colaboradorRepository.existsById(colaboradorId)) {
            throw new NaoEncontradoException("O colaborador não existe.");
        }
        return emprestimoRepository.findByColaboradorId(colaboradorId);
    }

    @Transactional
    public Emprestimo emprestar(Long equipamentoId, Long colaboradorId) {
        Equipamento equipamento = equipamentoRepository.findById(equipamentoId).orElseThrow(() ->
                new NaoEncontradoException("Equipamento não encontrado."));

        if (!colaboradorRepository.existsById(colaboradorId)) {
            throw new NaoEncontradoException("O colaborador não existe.");
        }

        if (emprestimoRepository.existsByColaboradorIdAndDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(
                colaboradorId, LocalDate.now())) {
            throw new ConflitoException("Colaborador possui empréstimo em atraso.");
        }

        equipamento.emprestar();
        equipamentoRepository.save(equipamento);

        Emprestimo emprestimo = new Emprestimo(equipamentoId, colaboradorId, LocalDate.now());
        return emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public Emprestimo devolver(Long id) {
        Emprestimo emprestimo = buscar(id);
        emprestimo.devolver(LocalDate.now());

        Equipamento equipamento = equipamentoRepository.findById(emprestimo.getEquipamentoId()).orElseThrow(() ->
                new NaoEncontradoException("Equipamento não encontrado."));
        equipamento.devolver();
        equipamentoRepository.save(equipamento);

        return emprestimoRepository.save(emprestimo);
    }
}