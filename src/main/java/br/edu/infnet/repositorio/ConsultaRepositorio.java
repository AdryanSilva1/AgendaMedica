package br.edu.infnet.repositorio;

import br.edu.infnet.modelo.Consulta;

public class ConsultaRepositorio extends RepositorioCsv<Consulta> {

    public ConsultaRepositorio() {
        super("dados/consultas.csv",
                "id;pacienteId;horarioId;tipo;dataHoraAgendamento;status;valorCobrado");
    }

    // Converte uma linha do CSV em uma consulta
    @Override
    protected Consulta deCsv(String linha) {
        return Consulta.deCsv(linha);
    }
}