package br.edu.infnet.repositorio;

import br.edu.infnet.modelo.Especialidade;

public class EspecialidadeRepositorio extends RepositorioCsv<Especialidade> {

    public EspecialidadeRepositorio() {
        super("dados/especialidades.csv", "id;nome;descricao;valorConsulta;precoAtivo");
    }

    // Converte uma linha do CSV em uma especialidade
    @Override
    protected Especialidade deCsv(String linha) {
        return Especialidade.deCsv(linha);
    }
}