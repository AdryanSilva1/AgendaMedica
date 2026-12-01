package br.edu.infnet.repositorio;

import br.edu.infnet.modelo.Paciente;

public class PacienteRepositorio extends RepositorioCsv<Paciente> {

    public PacienteRepositorio() {
        super("dados/pacientes.csv",
                "id;nome;email;senha;telefone;cpf;dataNascimento");
    }

    // Converte uma linha do CSV em um paciente
    @Override
    protected Paciente deCsv(String linha) {
        return Paciente.deCsv(linha);
    }
}