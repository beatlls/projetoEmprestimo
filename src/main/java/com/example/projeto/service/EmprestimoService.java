package com.example.projeto.service;

import com.example.projeto.dto.EmprestimoRequest;
import com.example.projeto.dto.EmprestimoResponse;
import com.example.projeto.exception.ConflitoException;
import com.example.projeto.exception.NaoEncontradoException;
import com.example.projeto.model.Colaborador;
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

    public EmprestimoResponse buscar(Long id) {
        return toResponse(buscarEntidade(id));
    }

    public List<EmprestimoResponse> listar(Boolean atrasados) {
        List<Emprestimo> emprestimos = Boolean.TRUE.equals(atrasados)
                ? emprestimoRepository.findByDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(LocalDate.now())
                : emprestimoRepository.findAll();

        return emprestimos.stream()
                .map(this::toResponse)
                .toList();
    }

    public List<EmprestimoResponse> listarDoColaborador(Long colaboradorId) {
        if (!colaboradorRepository.existsById(colaboradorId)) {
            throw new NaoEncontradoException("O colaborador não existe.");
        }
        return emprestimoRepository.findByColaboradorId(colaboradorId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public EmprestimoResponse emprestar(EmprestimoRequest pedido) {
        Equipamento equipamento = equipamentoRepository.findById(pedido.equipamentoId()).orElseThrow(() ->
                new NaoEncontradoException("Equipamento não encontrado."));

        if (!colaboradorRepository.existsById(pedido.colaboradorId())) {
            throw new NaoEncontradoException("O colaborador não existe.");
        }

        if (emprestimoRepository.existsByColaboradorIdAndDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(
                pedido.colaboradorId(), LocalDate.now())) {
            throw new ConflitoException("Colaborador possui empréstimo em atraso.");
        }

        equipamento.emprestar();
        equipamentoRepository.save(equipamento);

        Emprestimo emprestimo = new Emprestimo(pedido.equipamentoId(), pedido.colaboradorId(), LocalDate.now());
        Emprestimo salvo = emprestimoRepository.save(emprestimo);
        return toResponse(salvo);
    }

    @Transactional
    public EmprestimoResponse devolver(Long id) {
        Emprestimo emprestimo = buscarEntidade(id);
        emprestimo.devolver(LocalDate.now());

        Equipamento equipamento = equipamentoRepository.findById(emprestimo.getEquipamentoId()).orElseThrow(() ->
                new NaoEncontradoException("Equipamento não encontrado."));
        equipamento.devolver();
        equipamentoRepository.save(equipamento);

        Emprestimo salvo = emprestimoRepository.save(emprestimo);
        return toResponse(salvo);
    }

    private Emprestimo buscarEntidade(Long id) {
        return emprestimoRepository.findById(id).orElseThrow(() ->
                new NaoEncontradoException("O Id não existe. Tente novamente."));
    }

    private EmprestimoResponse toResponse(Emprestimo emprestimo) {
        String equipamentoNome = equipamentoRepository.findById(emprestimo.getEquipamentoId())
                .map(Equipamento::getNome)
                .orElse("Equipamento não encontrado");

        String colaboradorNome = colaboradorRepository.findById(emprestimo.getColaboradorId())
                .map(Colaborador::getNome)
                .orElse("Colaborador não encontrado");

        return new EmprestimoResponse(
                emprestimo.getId(),
                emprestimo.getEquipamentoId(),
                equipamentoNome,
                emprestimo.getColaboradorId(),
                colaboradorNome,
                emprestimo.getDataEmprestimo(),
                emprestimo.getDataPrevistaDevolucao(),
                emprestimo.getDataDevolucao(),
                emprestimo.isAtrasado()
        );
    }
}