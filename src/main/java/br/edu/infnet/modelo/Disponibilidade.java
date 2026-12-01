package br.edu.infnet.modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Duration;
import java.util.List;
import java.util.ArrayList;
import br.edu.infnet.repositorio.RegistroCsv;

public class Disponibilidade implements RegistroCsv {

    private int id;
    private int medicoId;
    private LocalDate data;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private int duracaoConsultaMin;

    public Disponibilidade(int id, int medicoId, LocalDate data,
                           LocalTime horaInicio, LocalTime horaFim, int duracaoConsultaMin) {
        this.id = id;
        this.medicoId = medicoId;
        this.data = data;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.duracaoConsultaMin = duracaoConsultaMin;
    }

    public int getId() {
        return id;
    }

    public int getMedicoId() {
        return medicoId;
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

    public int getDuracaoConsultaMin() {
        return duracaoConsultaMin;
    }

    // Gera os horarios de consulta dentro da disponibilidade
    public List<HorarioConsulta> gerarHorarios() {
        List<HorarioConsulta> horarios = new ArrayList<>();

        if (duracaoConsultaMin <= 0 || !horaInicio.isBefore(horaFim)) {
            throw new IllegalArgumentException("Disponibilidade invalida.");
        }

        LocalTime inicio = horaInicio;
        int identificador = 1;

        while (Duration.between(inicio, horaFim).toMinutes() >= duracaoConsultaMin) {
            LocalTime fim = inicio.plusMinutes(duracaoConsultaMin);

            HorarioConsulta horario = new HorarioConsulta(
                    identificador, id, data, inicio, fim);

            horarios.add(horario);
            inicio = fim;
            identificador++;
        }

        return horarios;
    }

    // Converte a disponibilidade em uma linha do CSV
    @Override
    public String paraCsv() {
        return id + ";" + medicoId + ";" + data + ";"
                + horaInicio + ";" + horaFim + ";" + duracaoConsultaMin;
    }

    // Cria uma disponibilidade a partir de uma linha do CSV
    public static Disponibilidade deCsv(String linha) {
        String[] campos = linha.split(";", -1);

        return new Disponibilidade(Integer.parseInt(campos[0]),
                Integer.parseInt(campos[1]), LocalDate.parse(campos[2]),
                LocalTime.parse(campos[3]), LocalTime.parse(campos[4]),
                Integer.parseInt(campos[5]));
    }
}