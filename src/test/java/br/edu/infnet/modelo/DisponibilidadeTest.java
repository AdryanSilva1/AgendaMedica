package br.edu.infnet.modelo;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DisponibilidadeTest {

    // Verifica a quantidade de horarios gerados
    @Test
    void testarGeracaoHorarios() {
        Disponibilidade disponibilidade = new Disponibilidade(
                1, 1, LocalDate.now().plusDays(1),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0), 30);

        List<HorarioConsulta> horarios =
                disponibilidade.gerarHorarios();

        assertEquals(4, horarios.size());
        assertEquals("LIVRE", horarios.get(0).getStatus());
    }

    // Verifica uma disponibilidade com duracao invalida
    @Test
    void testarDuracaoInvalida() {
        Disponibilidade disponibilidade = new Disponibilidade(
                1, 1, LocalDate.now().plusDays(1),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0), 0);

        assertThrows(IllegalArgumentException.class, () -> {
            disponibilidade.gerarHorarios();
        });
    }
}
