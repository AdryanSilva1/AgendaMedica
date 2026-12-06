
package br.edu.infnet.modelo;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ConsultaTest {

    // Verifica os dados de uma primeira consulta
    @Test
    void testarPrimeiraConsulta() {
        Consulta consulta = new Consulta(
                1, 1, 1, "PRIMEIRA",
                new BigDecimal("150"));

        assertEquals("AGENDADA", consulta.getStatus());
        assertEquals("PRIMEIRA", consulta.getTipo());
        assertEquals(new BigDecimal("150"),
                consulta.getValorCobrado());
    }

    // Verifica o armazenamento de um retorno gratuito
    @Test
    void testarRetorno() {
        Consulta consulta = new Consulta(
                1, 1, 1, "RETORNO", BigDecimal.ZERO);

        assertEquals("RETORNO", consulta.getTipo());
        assertEquals(BigDecimal.ZERO, consulta.getValorCobrado());
    }

    // Verifica o cancelamento da consulta
    @Test
    void testarCancelamento() {
        Consulta consulta = new Consulta(
                1, 1, 1, "PRIMEIRA",
                new BigDecimal("150"));

        consulta.cancelar();

        assertEquals("CANCELADA", consulta.getStatus());
    }

    // Verifica a realizacao da consulta
    @Test
    void testarRealizacao() {
        Consulta consulta = new Consulta(
                1, 1, 1, "PRIMEIRA",
                new BigDecimal("150"));

        consulta.realizar();

        assertEquals("REALIZADA", consulta.getStatus());
    }

    // Verifica o registro de falta do paciente
    @Test
    void testarFalta() {
        Consulta consulta = new Consulta(
                1, 1, 1, "PRIMEIRA",
                new BigDecimal("150"));

        consulta.registrarFalta();

        assertEquals("FALTA", consulta.getStatus());
    }
}
