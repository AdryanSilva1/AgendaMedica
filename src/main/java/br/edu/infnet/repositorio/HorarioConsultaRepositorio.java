package br.edu.infnet.repositorio;

import br.edu.infnet.modelo.HorarioConsulta;

public class HorarioConsultaRepositorio extends RepositorioCsv<HorarioConsulta> {

    public HorarioConsultaRepositorio() {
        super("dados/horarios.csv", "id;disponibilidadeId;data;horaInicio;horaFim;status");
    }

    // Converte uma linha do CSV em um horario de consulta
    @Override
    protected HorarioConsulta deCsv(String linha) {
        return HorarioConsulta.deCsv(linha);
    }
}