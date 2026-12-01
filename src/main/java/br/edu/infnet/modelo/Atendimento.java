package br.edu.infnet.modelo;

import br.edu.infnet.repositorio.RegistroCsv;

public class Atendimento implements RegistroCsv {

    private int id;
    private int consultaId;
    private int medicoId;
    private int duracaoRealMin;
    private String observacoes;

    public Atendimento(int id, int consultaId, int medicoId,
                       int duracaoRealMin, String observacoes) {
        this.id = id;
        this.consultaId = consultaId;
        this.medicoId = medicoId;
        this.duracaoRealMin = duracaoRealMin;
        this.observacoes = observacoes;
    }

    public int getId() {
        return id;
    }

    public int getConsultaId() {
        return consultaId;
    }

    public int getMedicoId() {
        return medicoId;
    }

    public int getDuracaoRealMin() {
        return duracaoRealMin;
    }

    public String getObservacoes() {
        return observacoes;
    }

    // Converte o atendimento em uma linha do CSV
    @Override
    public String paraCsv() {
        String texto = observacoes;

        if (texto == null) {
            texto = "";
        }

        return id + ";" + consultaId + ";" + medicoId + ";"
                + duracaoRealMin + ";" + texto;
    }

    // Cria um atendimento a partir de uma linha do CSV
    public static Atendimento deCsv(String linha) {
        String[] campos = linha.split(";", -1);

        return new Atendimento(Integer.parseInt(campos[0]),
                Integer.parseInt(campos[1]), Integer.parseInt(campos[2]),
                Integer.parseInt(campos[3]), campos[4]);
    }
}