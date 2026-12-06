package br.edu.infnet.controlador;

import br.edu.infnet.modelo.Consulta;
import br.edu.infnet.modelo.Disponibilidade;
import br.edu.infnet.modelo.HorarioConsulta;
import br.edu.infnet.servico.AgendaServico;
import br.edu.infnet.controlador.AutenticacaoControlador.Sessao;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AgendaControlador {

    private final AgendaServico agenda;
    private final AutenticacaoControlador autenticacao;

    public AgendaControlador(AgendaServico agenda, AutenticacaoControlador autenticacao) {
        this.agenda = agenda;
        this.autenticacao = autenticacao;
    }

    public record DisponibilidadeDados(LocalDate data, LocalTime inicio,
                                       LocalTime fim, int duracao) {}

    public record Agendamento(int horarioId, String tipo, Integer especialidadeId) {}

    public record Reagendamento(int horarioId) {}

    public record Presenca(boolean presente, int minutos, String observacoes) {}

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> erro(IllegalArgumentException erro) {
        return Map.of("erro", erro.getMessage());
    }

    @GetMapping
    public Map<String, String> inicio() {
        return Map.of("sistema", "Agenda Medica", "status", "online");
    }

    // Cadastra a disponibilidade do medico
    @PostMapping("/disponibilidades")
    public Disponibilidade disponibilidade(@RequestHeader("X-Token") String token,
                                           @RequestBody DisponibilidadeDados dados) {
        Sessao sessao = autenticacao.exigir(token, "MEDICO");
        int medicoId = sessao.id();

        return agenda.cadastrarDisponibilidade(medicoId, dados.data(),
                dados.inicio(), dados.fim(), dados.duracao());
    }

    // Busca os horarios disponiveis
    @GetMapping("/horarios")
    public List<HorarioConsulta> livres(
            @RequestParam(required = false) Integer medico,
            @RequestParam(required = false) Integer especialidade,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fim) {
        return agenda.buscarLivres(medico, especialidade, inicio, fim);
    }

    @GetMapping("/meus-horarios")
    public List<HorarioConsulta> meusHorarios(@RequestHeader("X-Token") String token) {
        Sessao sessao = autenticacao.exigir(token, "MEDICO");
        return agenda.horarios(sessao.id());
    }

    // Bloqueia um horario do medico
    @PostMapping("/horarios/{id}/bloquear")
    public HorarioConsulta bloquear(@RequestHeader("X-Token") String token,
                                    @PathVariable int id) {
        Sessao sessao = autenticacao.exigir(token, "MEDICO");
        return agenda.bloquear(sessao.id(), id, true);
    }

    // Desbloqueia um horario do medico
    @PostMapping("/horarios/{id}/desbloquear")
    public HorarioConsulta desbloquear(@RequestHeader("X-Token") String token,
                                       @PathVariable int id) {
        Sessao sessao = autenticacao.exigir(token, "MEDICO");
        return agenda.bloquear(sessao.id(), id, false);
    }

    // Agenda uma consulta para o paciente conectado
    @PostMapping("/consultas")
    public Consulta agendar(@RequestHeader("X-Token") String token,
                            @RequestBody Agendamento dados) {
        Sessao sessao = autenticacao.exigir(token, "PACIENTE");
        int pacienteId = sessao.id();

        return agenda.agendar(pacienteId, dados.horarioId(),
                dados.tipo(), dados.especialidadeId());
    }

    // Verifica se o paciente pode alterar a consulta
    private void verificarDonoConsulta(String token, int id) {
        Sessao sessao = autenticacao.exigir(token, "PACIENTE", "ADMINISTRADOR");

        if (sessao.perfil().equals("PACIENTE")) {
            Consulta consulta = agenda.consulta(id);

            if (consulta.getPacienteId() != sessao.id()) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            }
        }
    }

    @PostMapping("/consultas/{id}/cancelar")
    public Consulta cancelar(@RequestHeader("X-Token") String token,
                             @PathVariable int id) {
        verificarDonoConsulta(token, id);
        return agenda.cancelar(id);
    }

    @PostMapping("/consultas/{id}/reagendar")
    public Consulta reagendar(@RequestHeader("X-Token") String token,
                              @PathVariable int id, @RequestBody Reagendamento dados) {
        verificarDonoConsulta(token, id);
        return agenda.reagendar(id, dados.horarioId());
    }

    // Registra o atendimento ou a falta do paciente
    @PostMapping("/consultas/{id}/atendimento")
    public Consulta atender(@RequestHeader("X-Token") String token,
                            @PathVariable int id, @RequestBody Presenca dados) {
        Sessao sessao = autenticacao.exigir(token, "MEDICO");
        Consulta consulta = agenda.consulta(id);

        int horarioId = consulta.getHorarioId();
        int medicoId = agenda.medicoDoHorario(horarioId);

        if (medicoId != sessao.id()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return agenda.atender(id, dados.presente(),
                dados.minutos(), dados.observacoes());
    }

    // Lista as consultas de acordo com o perfil
    @GetMapping("/consultas")
    public List<Consulta> consultas(@RequestHeader("X-Token") String token,
                                    @RequestParam(required = false) LocalDate inicio,
                                    @RequestParam(required = false) LocalDate fim) {
        Sessao sessao = autenticacao.exigir(token, "MEDICO", "PACIENTE", "ADMINISTRADOR");

        Integer medicoId = null;
        Integer pacienteId = null;

        if (sessao.perfil().equals("MEDICO")) {
            medicoId = sessao.id();
        } else if (sessao.perfil().equals("PACIENTE")) {
            pacienteId = sessao.id();
        }

        return agenda.agenda(medicoId, pacienteId, inicio, fim);
    }

    // Consulta os indicadores do sistema
    @GetMapping("/indicadores")
    public Map<String, Object> indicadores(@RequestHeader("X-Token") String token,
                                           @RequestParam(required = false) Integer medico,
                                           @RequestParam(required = false) LocalDate inicio,
                                           @RequestParam(required = false) LocalDate fim) {
        Sessao sessao = autenticacao.exigir(token, "MEDICO", "ADMINISTRADOR");

        if (sessao.perfil().equals("MEDICO")) {
            medico = sessao.id();
        }

        return agenda.indicadores(medico, inicio, fim);
    }
}