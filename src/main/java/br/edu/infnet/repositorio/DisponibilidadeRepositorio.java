package br.edu.infnet.repositorio;

import br.edu.infnet.modelo.Disponibilidade;

public class DisponibilidadeRepositorio extends RepositorioCsv<Disponibilidade> {

    public DisponibilidadeRepositorio() {
        super("dados/disponibilidades.csv",
                "id;medicoId;data;horaInicio;horaFim;duracaoConsultaMin");
    }

    // Converte uma linha do CSV em uma disponibilidade
    @Override
    protected Disponibilidade deCsv(String linha) {
        return Disponibilidade.deCsv(linha);
    }
}