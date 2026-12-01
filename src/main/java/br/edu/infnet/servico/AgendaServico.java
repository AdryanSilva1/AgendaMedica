package br.edu.infnet.servico;

import br.edu.infnet.modelo.*;
import br.edu.infnet.repositorio.*;
import org.springframework.stereotype.Service;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;

@Service
public class AgendaServico {

    private final DisponibilidadeRepositorio disponibilidades = new DisponibilidadeRepositorio();
    private final HorarioConsultaRepositorio horarios = new HorarioConsultaRepositorio();
    private final ConsultaRepositorio consultas = new ConsultaRepositorio();
    private final AtendimentoRepositorio atendimentos = new AtendimentoRepositorio();
    private final ItemPrecoRepositorio precos = new ItemPrecoRepositorio();
    private final MedicoRepositorio medicos = new MedicoRepositorio();
    private final PacienteRepositorio pacientes = new PacienteRepositorio();

    private <T> T exigir(T objeto) {
        if (objeto == null) {
            throw new IllegalArgumentException("Registro nao encontrado.");
        }
        return objeto;
    }

    private void validar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new IllegalArgumentException(mensagem);
        }
    }

    public int medicoDoHorario(int id) {
        HorarioConsulta horario = exigir(horarios.buscarPorId(id));
        Disponibilidade disponibilidade = exigir(disponibilidades.buscarPorId(horario.getDisponibilidadeId()));
        return disponibilidade.getMedicoId();
    }

    public Consulta consulta(int id) {
        return exigir(consultas.buscarPorId(id));
    }

    private boolean possuiEspecialidade(int medicoId, int especialidadeId) {
        Medico medico = exigir(medicos.buscarPorId(medicoId));

        for (Especialidade especialidade : medico.getEspecialidades()) {
            if (especialidade.getId() == especialidadeId) {
                return true;
            }
        }

        return false;
    }

    // Cadastra a disponibilidade e gera os horarios
    public synchronized Disponibilidade cadastrarDisponibilidade(int medico, LocalDate data, LocalTime inicio, LocalTime fim, int duracao) {
        exigir(medicos.buscarPorId(medico));

        validar(data != null && inicio != null && fim != null, "Data ou horario invalido.");
        validar(LocalDateTime.of(data, inicio).isAfter(LocalDateTime.now()), "Data ou horario invalido.");
        validar(duracao > 0 && Duration.between(inicio, fim).toMinutes() >= duracao, "Duracao invalida.");

        for (Disponibilidade disponibilidade : disponibilidades.listar()) {
            if (disponibilidade.getMedicoId() == medico && disponibilidade.getData().equals(data)) {
                if (inicio.isBefore(disponibilidade.getHoraFim()) && fim.isAfter(disponibilidade.getHoraInicio())) {
                    throw new IllegalArgumentException("Periodo sobreposto.");
                }
            }
        }

        Disponibilidade disponibilidade = new Disponibilidade(disponibilidades.proximoId(), medico, data, inicio, fim, duracao);
        disponibilidades.adicionar(disponibilidade);

        for (HorarioConsulta horario : disponibilidade.gerarHorarios()) {
            HorarioConsulta novo = new HorarioConsulta(horarios.proximoId(), disponibilidade.getId(), data, horario.getHoraInicio(), horario.getHoraFim());
            horarios.adicionar(novo);
        }

        return disponibilidade;
    }

    // Busca os horarios disponiveis
    public List<HorarioConsulta> buscarLivres(Integer medico, Integer especialidade, LocalDate inicio, LocalDate fim) {
        List<HorarioConsulta> resultado = new ArrayList<>();

        for (HorarioConsulta horario : horarios.listar()) {
            int medicoId = medicoDoHorario(horario.getId());

            if (!horario.getStatus().equals("LIVRE")) {
                continue;
            }

            if (!LocalDateTime.of(horario.getData(), horario.getHoraInicio()).isAfter(LocalDateTime.now())) {
                continue;
            }

            if (medico != null && medicoId != medico) {
                continue;
            }

            if (especialidade != null && !possuiEspecialidade(medicoId, especialidade)) {
                continue;
            }

            if (inicio != null && horario.getData().isBefore(inicio)) {
                continue;
            }

            if (fim != null && horario.getData().isAfter(fim)) {
                continue;
            }

            resultado.add(horario);
        }

        return resultado;
    }

    // Bloqueia ou desbloqueia um horario
    public synchronized HorarioConsulta bloquear(int medico, int id, boolean bloquear) {
        HorarioConsulta horario = exigir(horarios.buscarPorId(id));

        validar(medicoDoHorario(id) == medico, "Horario de outro medico.");

        if (bloquear) {
            validar(horario.getStatus().equals("LIVRE"), "Status invalido para operacao.");
            horario.bloquear();
        } else {
            validar(horario.getStatus().equals("BLOQUEADO"), "Status invalido para operacao.");
            horario.desbloquear();
        }

        horarios.atualizar(horario);
        return horario;
    }

    // Agenda uma consulta
    public synchronized Consulta agendar(int paciente, int horario, String tipo, Integer precoId) {
        exigir(pacientes.buscarPorId(paciente));

        HorarioConsulta horarioConsulta = exigir(horarios.buscarPorId(horario));

        validar(horarioConsulta.getStatus().equals("LIVRE"), "Horario indisponivel.");
        validar(LocalDateTime.of(horarioConsulta.getData(), horarioConsulta.getHoraInicio()).isAfter(LocalDateTime.now()), "Horario indisponivel.");
        validar("PRIMEIRA".equals(tipo) || "RETORNO".equals(tipo), "Tipo invalido.");

        BigDecimal valor = BigDecimal.ZERO;

        if (tipo.equals("PRIMEIRA")) {
            validar(precoId != null, "Informe o preco da consulta.");

            ItemPreco preco = exigir(precos.buscarPorId(precoId));

            validar(preco.isAtivo(), "Preco incompativel.");
            validar(preco.getTipo().equals("CONSULTA"), "Preco incompativel.");
            validar(preco.getEspecialidadeId() != null, "Preco incompativel.");

            int medicoId = medicoDoHorario(horario);

            validar(possuiEspecialidade(medicoId, preco.getEspecialidadeId()), "Preco incompativel.");

            valor = preco.getValor();
        }

        Consulta consulta = new Consulta(consultas.proximoId(), paciente, horario, tipo, valor);

        horarioConsulta.ocupar();
        horarios.atualizar(horarioConsulta);
        consultas.adicionar(consulta);

        return consulta;
    }

    // Cancela a consulta e libera o horario
    public synchronized Consulta cancelar(int id) {
        Consulta consulta = consulta(id);

        validar(consulta.getStatus().equals("AGENDADA"), "Consulta nao esta agendada.");

        HorarioConsulta horario = exigir(horarios.buscarPorId(consulta.getHorarioId()));

        consulta.cancelar();
        horario.liberar();

        consultas.atualizar(consulta);
        horarios.atualizar(horario);

        return consulta;
    }

    // Reagenda a consulta mantendo o medico e o valor
    public synchronized Consulta reagendar(int id, int novoHorario) {
        Consulta antiga = consulta(id);

        validar(antiga.getStatus().equals("AGENDADA"), "Consulta nao esta agendada.");

        HorarioConsulta novo = exigir(horarios.buscarPorId(novoHorario));

        validar(novo.getStatus().equals("LIVRE"), "Novo horario invalido.");
        validar(medicoDoHorario(novoHorario) == medicoDoHorario(antiga.getHorarioId()), "Novo horario invalido.");
        validar(LocalDateTime.of(novo.getData(), novo.getHoraInicio()).isAfter(LocalDateTime.now()), "Novo horario invalido.");

        Consulta consulta = new Consulta(consultas.proximoId(), antiga.getPacienteId(), novoHorario, antiga.getTipo(), antiga.getValorCobrado());

        novo.ocupar();
        horarios.atualizar(novo);
        consultas.adicionar(consulta);

        cancelar(id);

        return consulta;
    }

    // Registra o atendimento ou a falta do paciente
    public synchronized Consulta atender(int id, boolean presente, int minutos, String observacoes) {
        Consulta consulta = consulta(id);

        validar(consulta.getStatus().equals("AGENDADA"), "Consulta nao esta agendada.");

        HorarioConsulta horario = exigir(horarios.buscarPorId(consulta.getHorarioId()));

        validar(!LocalDateTime.of(horario.getData(), horario.getHoraInicio()).isAfter(LocalDateTime.now()), "Consulta ainda nao iniciou.");

        if (presente) {
            validar(minutos > 0, "Duracao invalida.");

            if (observacoes == null) {
                observacoes = "";
            }

            texto(observacoes);

            int medicoId = medicoDoHorario(consulta.getHorarioId());

            Atendimento atendimento = new Atendimento(atendimentos.proximoId(), id, medicoId, minutos, observacoes);

            atendimentos.adicionar(atendimento);
            consulta.realizar();
        } else {
            consulta.registrarFalta();
        }

        consultas.atualizar(consulta);
        return consulta;
    }

    // Consulta os agendamentos conforme os filtros
    public List<Consulta> agenda(Integer medico, Integer paciente, LocalDate inicio, LocalDate fim) {
        List<Consulta> resultado = new ArrayList<>();

        for (Consulta consulta : consultas.listar()) {
            HorarioConsulta horario = exigir(horarios.buscarPorId(consulta.getHorarioId()));

            if (medico != null && medicoDoHorario(horario.getId()) != medico) {
                continue;
            }

            if (paciente != null && consulta.getPacienteId() != paciente) {
                continue;
            }

            if (inicio != null && horario.getData().isBefore(inicio)) {
                continue;
            }

            if (fim != null && horario.getData().isAfter(fim)) {
                continue;
            }

            resultado.add(consulta);
        }

        return resultado;
    }

    public List<HorarioConsulta> horarios(int medico) {
        List<HorarioConsulta> resultado = new ArrayList<>();

        for (HorarioConsulta horario : horarios.listar()) {
            if (medicoDoHorario(horario.getId()) == medico) {
                resultado.add(horario);
            }
        }

        return resultado;
    }

    // Calcula os indicadores das consultas
    public Map<String, Object> indicadores(Integer medico, LocalDate inicio, LocalDate fim) {
        List<Consulta> lista = agenda(medico, null, inicio, fim);

        long agendadas = 0;
        long realizadas = 0;
        long canceladas = 0;
        long faltas = 0;
        int minutos = 0;

        for (Consulta consulta : lista) {
            String status = consulta.getStatus();

            if (status.equals("AGENDADA")) {
                agendadas++;
            } else if (status.equals("REALIZADA")) {
                realizadas++;
            } else if (status.equals("CANCELADA")) {
                canceladas++;
            } else if (status.equals("FALTA")) {
                faltas++;
            }
        }

        for (Atendimento atendimento : atendimentos.listar()) {
            for (Consulta consulta : lista) {
                if (atendimento.getConsultaId() == consulta.getId()) {
                    minutos += atendimento.getDuracaoRealMin();
                    break;
                }
            }
        }

        Map<String, Object> resultado = new LinkedHashMap<>();

        resultado.put("AGENDADA", agendadas);
        resultado.put("REALIZADA", realizadas);
        resultado.put("CANCELADA", canceladas);
        resultado.put("FALTA", faltas);
        resultado.put("horasTrabalhadas", minutos / 60.0);
        resultado.put("totalFaturado", new Indicadores().totalFaturado(lista));

        return resultado;
    }

    // Valida textos armazenados nos arquivos CSV
    private void texto(String valor) {
        validar(valor != null && !valor.contains(";") && !valor.contains("\n") && !valor.contains("\r"), "Texto invalido para CSV.");
    }

    public synchronized ItemPreco cadastrarPreco(Integer especialidade, String tipo, String nome, BigDecimal valor) {
        texto(nome);

        validar(!nome.isBlank(), "Preco invalido.");
        validar(valor != null && valor.signum() >= 0, "Preco invalido.");
        validar("CONSULTA".equals(tipo), "Preco invalido.");
        validar(especialidade != null, "Especialidade obrigatoria.");

        EspecialidadeRepositorio repositorio = new EspecialidadeRepositorio();
        exigir(repositorio.buscarPorId(especialidade));

        for (ItemPreco preco : precos.listar()) {
            if (preco.getTipo().equals("CONSULTA") && especialidade.equals(preco.getEspecialidadeId())) {
                throw new IllegalArgumentException("Especialidade ja possui preco. Utilize a alteracao.");
            }
        }

        ItemPreco preco = new ItemPreco(precos.proximoId(), especialidade, tipo, nome, valor);

        precos.adicionar(preco);
        return preco;
    }

    public synchronized ItemPreco alterarPreco(int id, BigDecimal valor, boolean ativo) {
        ItemPreco preco = exigir(precos.buscarPorId(id));

        validar(preco.getTipo().equals("CONSULTA"), "Apenas precos de consulta.");
        validar(valor != null && valor.signum() >= 0, "Valor invalido.");

        preco.alterarValor(valor);

        if (ativo) {
            preco.ativar();
        } else {
            preco.desativar();
        }

        precos.atualizar(preco);
        return preco;
    }

    public List<ItemPreco> precos(boolean todos) {
        List<ItemPreco> resultado = new ArrayList<>();

        for (ItemPreco preco : precos.listar()) {
            if (preco.getTipo().equals("CONSULTA")) {
                if (todos || preco.isAtivo()) {
                    resultado.add(preco);
                }
            }
        }

        return resultado;
    }
}

//ASS:
// ADX-001 | 763869dea24671cf41db384010d78cab2f384f0fdb5f537fbb30c36061ddbda7a407fb2a7b2ec6027e14
// TAG: 8e85e8c504372f3b6a909a6c61a8718a