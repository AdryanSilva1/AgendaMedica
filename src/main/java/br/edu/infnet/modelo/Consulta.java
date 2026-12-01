package br.edu.infnet.modelo;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import br.edu.infnet.repositorio.RegistroCsv;

public class Consulta implements RegistroCsv {

    private int id;
    private int pacienteId;
    private int horarioId;
    private String tipo;
    private LocalDateTime dataHoraAgendamento;
    private String status;
    private BigDecimal valorCobrado;

    public Consulta(int id, int pacienteId, int horarioId,
                    String tipo, BigDecimal valorCobrado) {
        this.id = id;
        this.pacienteId = pacienteId;
        this.horarioId = horarioId;
        this.tipo = tipo;
        this.valorCobrado = valorCobrado;
        this.dataHoraAgendamento = LocalDateTime.now();
        this.status = "AGENDADA";
    }

    public int getId() {
        return id;
    }

    public int getPacienteId() {
        return pacienteId;
    }

    public int getHorarioId() {
        return horarioId;
    }

    public String getTipo() {
        return tipo;
    }

    public LocalDateTime getDataHoraAgendamento() {
        return dataHoraAgendamento;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getValorCobrado() {
        return valorCobrado;
    }

    // Cancela uma consulta agendada
    public void cancelar() {
        if (status.equals("AGENDADA")) {
            status = "CANCELADA";
        }
    }

    // Registra a realizacao da consulta
    public void realizar() {
        if (status.equals("AGENDADA")) {
            status = "REALIZADA";
        }
    }

    // Registra a falta do paciente
    public void registrarFalta() {
        if (status.equals("AGENDADA")) {
            status = "FALTA";
        }
    }

    // Converte a consulta em uma linha do CSV
    @Override
    public String paraCsv() {
        return id + ";" + pacienteId + ";" + horarioId + ";"
                + tipo + ";" + dataHoraAgendamento + ";" + status + ";" + valorCobrado;
    }

    // Cria uma consulta a partir de uma linha do CSV
    public static Consulta deCsv(String linha) {
        String[] campos = linha.split(";", -1);

        Consulta consulta = new Consulta(Integer.parseInt(campos[0]),
                Integer.parseInt(campos[1]), Integer.parseInt(campos[2]),
                campos[3], new BigDecimal(campos[6]));

        consulta.dataHoraAgendamento = LocalDateTime.parse(campos[4]);
        consulta.status = campos[5];

        return consulta;
    }
}