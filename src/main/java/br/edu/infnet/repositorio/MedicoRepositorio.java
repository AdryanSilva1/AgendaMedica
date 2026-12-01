package br.edu.infnet.repositorio;

import br.edu.infnet.modelo.Medico;

public class MedicoRepositorio extends RepositorioCsv<Medico> {

    public MedicoRepositorio() {
        super("dados/medicos.csv",
                "id;nome;email;senha;telefone;crm;especialidadeIds");
    }

    // Converte uma linha do CSV em um medico
    @Override
    protected Medico deCsv(String linha) {
        return Medico.deCsv(linha);
    }
}