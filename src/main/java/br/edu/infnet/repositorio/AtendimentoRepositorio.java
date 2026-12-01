package br.edu.infnet.repositorio;

import br.edu.infnet.modelo.Atendimento;

public class AtendimentoRepositorio extends RepositorioCsv<Atendimento> {

    public AtendimentoRepositorio() {
        super("dados/atendimentos.csv",
                "id;consultaId;medicoId;duracaoRealMin;observacoes");
    }

    // Converte uma linha do CSV em um atendimento
    @Override
    protected Atendimento deCsv(String linha) {
        return Atendimento.deCsv(linha);
    }
}