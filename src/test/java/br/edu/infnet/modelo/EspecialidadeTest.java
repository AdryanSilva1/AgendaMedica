package br.edu.infnet.modelo;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class EspecialidadeTest {

    // Verifica os dados da especialidade
    @Test
    void testarEspecialidade() {
        Especialidade especialidade = new Especialidade(
                1, "Cardiologia", "Cuidados do coracao");

        assertEquals(1, especialidade.getId());
        assertEquals("Cardiologia", especialidade.getNome());
        assertFalse(especialidade.isPrecoAtivo());
    }

    // Verifica a alteracao do valor da consulta
    @Test
    void testarAlteracaoPreco() {
        Especialidade especialidade = new Especialidade(
                1, "Cardiologia", "Cuidados do coracao");

        especialidade.setValorConsulta(new BigDecimal("150"));
        especialidade.setPrecoAtivo(true);

        assertEquals(new BigDecimal("150"),
                especialidade.getValorConsulta());

        assertTrue(especialidade.isPrecoAtivo());
    }

    // Verifica a conversao dos dados para CSV
    @Test
    void testarCsv() {
        Especialidade especialidade = Especialidade.deCsv(
                "1;Cardiologia;Cuidados do coracao;150;true");

        assertEquals("Cardiologia", especialidade.getNome());
        assertEquals(new BigDecimal("150"),
                especialidade.getValorConsulta());

        assertTrue(especialidade.isPrecoAtivo());

        assertEquals("1;Cardiologia;Cuidados do coracao;150;true",
                especialidade.paraCsv());
    }
}
