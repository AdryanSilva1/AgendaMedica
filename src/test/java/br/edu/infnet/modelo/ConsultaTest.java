package br.edu.infnet.modelo;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class HorarioConsultaTest {

    // Cria um horario para os testes
    private HorarioConsulta criarHorario() {
        return new HorarioConsulta(
                1, 1, LocalDate.now().plusDays(1),
                LocalTime.of(8, 0),
                LocalTime.of(8, 30));
    }

    // Verifica o bloqueio de um horario livre
    @Test
    void testarBloqueio() {
        HorarioConsulta horario = criarHorario();

        horario.bloquear();

        assertEquals("BLOQUEADO", horario.getStatus());
    }

    // Verifica o desbloqueio de um horario
    @Test
    void testarDesbloqueio() {
        HorarioConsulta horario = criarHorario();

        horario.bloquear();
        horario.desbloquear();

        assertEquals("LIVRE", horario.getStatus());
    }

    // Verifica a ocupacao de um horario livre
    @Test
    void testarOcupacao() {
        HorarioConsulta horario = criarHorario();

        horario.ocupar();

        assertEquals("OCUPADO", horario.getStatus());
    }

    // Verifica a liberacao de um horario ocupado
    @Test
    void testarLiberacao() {
        HorarioConsulta horario = criarHorario();

        horario.ocupar();
        horario.liberar();

        assertEquals("LIVRE", horario.getStatus());
    }

    // Verifica se um horario bloqueado permanece bloqueado
    @Test
    void testarOcupacaoHorarioBloqueado() {
        HorarioConsulta horario = criarHorario();

        horario.bloquear();
        horario.ocupar();

        assertEquals("BLOQUEADO", horario.getStatus());
    }
}
