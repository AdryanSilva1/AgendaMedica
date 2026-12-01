package br.edu.infnet.modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import br.edu.infnet.repositorio.RegistroCsv;

public class HorarioConsulta implements RegistroCsv {

    private int id;
    private int disponibilidadeId;
    private LocalDate data;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private String status;

    public HorarioConsulta(int id, int disponibilidadeId, LocalDate data,
                           LocalTime horaInicio, LocalTime horaFim) {
        this.id = id;
        this.disponibilidadeId = disponibilidadeId;
        this.data = data;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.status = "LIVRE";
    }

    public int getId() {
        return id;
    }

    public int getDisponibilidadeId() {
        return disponibilidadeId;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFim() {
        return horaFim;
    }

    public String getStatus() {
        return status;
    }

    // Ocupa um horario livre
    public void ocupar() {
        if (status.equals("LIVRE")) {
            status = "OCUPADO";
        }
    }

    // Libera um horario ocupado
    public void liberar() {
        if (status.equals("OCUPADO")) {
            status = "LIVRE";
        }
    }

    // Bloqueia um horario livre
    public void bloquear() {
        if (status.equals("LIVRE")) {
            status = "BLOQUEADO";
        }
    }

    // Desbloqueia um horario
    public void desbloquear() {
        if (status.equals("BLOQUEADO")) {
            status = "LIVRE";
        }
    }

    // Converte o horario em uma linha do CSV
    @Override
    public String paraCsv() {
        return id + ";" + disponibilidadeId + ";" + data + ";"
                + horaInicio + ";" + horaFim + ";" + status;
    }

    // Cria um horario a partir de uma linha do CSV
    public static HorarioConsulta deCsv(String linha) {
        String[] campos = linha.split(";", -1);

        HorarioConsulta horario = new HorarioConsulta(
                Integer.parseInt(campos[0]), Integer.parseInt(campos[1]),
                LocalDate.parse(campos[2]), LocalTime.parse(campos[3]),
                LocalTime.parse(campos[4]));

        horario.status = campos[5];

        return horario;
    }
}