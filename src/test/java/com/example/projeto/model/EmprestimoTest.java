package com.example.projeto.model;

import com.example.projeto.exception.ConflitoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class EmprestimoTest {

    @Test
    void criarEmprestimoDefinePrazoDeQuatorzeDias() {
        LocalDate hoje = LocalDate.of(2026, 11, 14);

        Emprestimo emprestimo = new Emprestimo(1L, 1L, hoje);

        assertEquals(LocalDate.of(2026, 11, 14), emprestimo.getDataEmprestimo());
        assertEquals(LocalDate.of(2026, 11, 28), emprestimo.getDataPrevistaDevolucao());
    }

    @Test
    void devolverEmprestimoAbertoRegistraDataDeDevolucao() {
        Emprestimo emprestimo = new Emprestimo(1L, 1L, LocalDate.of(2026, 11, 14));
        LocalDate dataDevolucao = LocalDate.of(2026, 11, 20);

        emprestimo.devolver(dataDevolucao);

        assertEquals(LocalDate.of(2026, 11, 20), emprestimo.getDataDevolucao());
    }

    @Test
    void naoPermiteDevolverEmprestimoDuasVezes() {
        Emprestimo emprestimo = new Emprestimo(1L, 1L, LocalDate.of(2026, 11, 14));
        emprestimo.devolver(LocalDate.of(2026, 11, 20));

        assertThrows(ConflitoException.class, () -> emprestimo.devolver(LocalDate.of(2026, 11, 21)));
    }

    @Test
    void estaAtrasadoQuandoPrazoPassouENaoFoiDevolvido() {
        Emprestimo emprestimo = new Emprestimo(1L, 1L, LocalDate.of(2026, 10, 27));

        boolean atrasado = emprestimo.estaAtrasadoEm(LocalDate.of(2026, 11, 14));

        assertTrue(atrasado);
    }

    @Test
    void naoEstaAtrasadoQuandoAindaEstaDentroDoPrazo() {
        Emprestimo emprestimo = new Emprestimo(1L, 1L, LocalDate.of(2026, 11, 6));

        boolean atrasado = emprestimo.estaAtrasadoEm(LocalDate.of(2026, 11, 14));

        assertFalse(atrasado);
    }

    @Test
    void naoEstaAtrasadoQuandoJaFoiDevolvido() {
        Emprestimo emprestimo = new Emprestimo(1L, 1L, LocalDate.of(2026, 10, 27));
        emprestimo.devolver(LocalDate.of(2026, 11, 12));

        boolean atrasado = emprestimo.estaAtrasadoEm(LocalDate.of(2026, 11, 14));

        assertFalse(atrasado);
    }

    @Test
    void naoEstaAtrasadoNoProprioDiaDoPrazo() {
        Emprestimo emprestimo = new Emprestimo(1L, 1L, LocalDate.of(2026, 10, 31));

        boolean atrasado = emprestimo.estaAtrasadoEm(LocalDate.of(2026, 11, 14));

        assertFalse(atrasado);
    }
}
