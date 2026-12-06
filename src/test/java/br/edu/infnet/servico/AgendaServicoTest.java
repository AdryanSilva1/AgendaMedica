
package br.edu.infnet.servico;

import br.edu.infnet.modelo.*;
import br.edu.infnet.repositorio.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgendaServicoTest {

    @Mock
    private DisponibilidadeRepositorio disponibilidades;

    @Mock
    private HorarioConsultaRepositorio horarios;

    @Mock
    private ConsultaRepositorio consultas;

    @Mock
    private AtendimentoRepositorio atendimentos;

    @Mock
    private EspecialidadeRepositorio especialidades;

    @Mock
    private MedicoRepositorio medicos;

    @Mock
    private PacienteRepositorio pacientes;

    @InjectMocks
    private AgendaServico servico;

    private HorarioConsulta horario;
    private Disponibilidade disponibilidade;

    // Prepara os dados utilizados nos testes
    @BeforeEach
    void preparar() {
        LocalDate data = LocalDate.now().plusDays(1);

        disponibilidade = new Disponibilidade(
                1, 1, data,
                LocalTime.of(8, 0),
                LocalTime.of(10, 0), 30);

        horario = new HorarioConsulta(
                1, 1, data,
                LocalTime.of(8, 0),
                LocalTime.of(8, 30));
    }

    // Testa o bloqueio de um horario livre
    @Test
    void testarBloqueio() {
        when(horarios.buscarPorId(1)).thenReturn(horario);

        when(disponibilidades.buscarPorId(1))
                .thenReturn(disponibilidade);

        servico.bloquear(1, 1, true);

        assertEquals("BLOQUEADO", horario.getStatus());

        verify(horarios).atualizar(horario);
    }

    // Testa o desbloqueio de um horario
    @Test
    void testarDesbloqueio() {
        horario.bloquear();

        when(horarios.buscarPorId(1)).thenReturn(horario);

        when(disponibilidades.buscarPorId(1))
                .thenReturn(disponibilidade);

        servico.bloquear(1, 1, false);

        assertEquals("LIVRE", horario.getStatus());

        verify(horarios).atualizar(horario);
    }

    // Testa a tentativa de bloquear um horario ocupado
    @Test
    void testarBloqueioHorarioOcupado() {
        horario.ocupar();

        when(horarios.buscarPorId(1)).thenReturn(horario);

        when(disponibilidades.buscarPorId(1))
                .thenReturn(disponibilidade);

        assertThrows(IllegalArgumentException.class, () -> {
            servico.bloquear(1, 1, true);
        });

        assertEquals("OCUPADO", horario.getStatus());
    }

    // Testa o valor de uma primeira consulta
    @Test
    void testarPrimeiraConsulta() {
        Paciente paciente = mock(Paciente.class);
        Medico medico = mock(Medico.class);

        Especialidade especialidade = new Especialidade(
                1, "Cardiologia", "Cuidados do coracao");

        especialidade.setValorConsulta(new BigDecimal("150"));
        especialidade.setPrecoAtivo(true);

        when(pacientes.buscarPorId(1)).thenReturn(paciente);
        when(horarios.buscarPorId(1)).thenReturn(horario);

        when(especialidades.buscarPorId(1))
                .thenReturn(especialidade);

        when(disponibilidades.buscarPorId(1))
                .thenReturn(disponibilidade);

        when(medicos.buscarPorId(1)).thenReturn(medico);

        when(medico.getEspecialidades())
                .thenReturn(List.of(especialidade));

        when(consultas.proximoId()).thenReturn(1);

        Consulta consulta = servico.agendar(
                1, 1, "PRIMEIRA", 1);

        assertEquals(new BigDecimal("150"),
                consulta.getValorCobrado());

        assertEquals("AGENDADA", consulta.getStatus());
        assertEquals("OCUPADO", horario.getStatus());

        verify(consultas).adicionar(consulta);
    }

    // Testa o agendamento de um retorno gratuito
    @Test
    void testarRetornoGratuito() {
        Paciente paciente = mock(Paciente.class);

        when(pacientes.buscarPorId(1)).thenReturn(paciente);
        when(horarios.buscarPorId(1)).thenReturn(horario);
        when(consultas.proximoId()).thenReturn(1);

        Consulta consulta = servico.agendar(
                1, 1, "RETORNO", null);

        assertEquals(BigDecimal.ZERO,
                consulta.getValorCobrado());

        assertEquals("RETORNO", consulta.getTipo());
        assertEquals("OCUPADO", horario.getStatus());
    }

    // Testa o agendamento de um horario bloqueado
    @Test
    void testarAgendamentoBloqueado() {
        Paciente paciente = mock(Paciente.class);

        horario.bloquear();

        when(pacientes.buscarPorId(1)).thenReturn(paciente);
        when(horarios.buscarPorId(1)).thenReturn(horario);

        assertThrows(IllegalArgumentException.class, () -> {
            servico.agendar(1, 1, "RETORNO", null);
        });

        assertEquals("BLOQUEADO", horario.getStatus());
    }

    // Testa o cancelamento e a liberacao do horario
    @Test
    void testarCancelamento() {
        horario.ocupar();

        Consulta consulta = new Consulta(
                1, 1, 1, "PRIMEIRA",
                new BigDecimal("150"));

        when(consultas.buscarPorId(1)).thenReturn(consulta);
        when(horarios.buscarPorId(1)).thenReturn(horario);

        servico.cancelar(1);

        assertEquals("CANCELADA", consulta.getStatus());
        assertEquals("LIVRE", horario.getStatus());

        verify(consultas).atualizar(consulta);
        verify(horarios).atualizar(horario);
    }
}
