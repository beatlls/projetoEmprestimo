package com.example.projeto.model;

import com.example.projeto.exception.ConflitoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EquipamentoTest {

    @Test
    void emprestarEquipamentoDisponivelFicaIndisponivel() {
        Equipamento equipamento = new Equipamento();
        equipamento.setDisponivel(true);

        equipamento.emprestar();

        assertFalse(equipamento.isDisponivel());
    }

    @Test
    void naoPermiteEmprestarEquipamentoIndisponivel() {
        Equipamento equipamento = new Equipamento();
        equipamento.setDisponivel(true);
        equipamento.emprestar();

        assertThrows(ConflitoException.class, () -> equipamento.emprestar());
    }

    @Test
    void devolverEquipamentoVoltaAFicarDisponivel() {
        Equipamento equipamento = new Equipamento();
        equipamento.setDisponivel(true);
        equipamento.emprestar();

        equipamento.devolver();

        assertTrue(equipamento.isDisponivel());
    }
}
