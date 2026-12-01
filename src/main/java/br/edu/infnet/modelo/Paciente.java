package br.edu.infnet.modelo;

public class Paciente extends Usuario {

    private String cpf;
    private String dataNascimento;

    public Paciente(int id, String nome, String email, String senha,
                    String telefone, String cpf, String dataNascimento) {
        super(id, nome, email, senha, telefone);
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
    }

    public String getCpf() {
        return cpf;
    }

    public String getDataNascimento() {
        return dataNascimento;
    }

    // Converte os dados do paciente em uma linha do CSV
    @Override
    public String paraCsv() {
        return getId() + ";" + getNome() + ";" + getEmail() + ";"
                + getSenha() + ";" + getTelefone() + ";" + cpf + ";" + dataNascimento;
    }

    // Cria um paciente a partir de uma linha do CSV
    public static Paciente deCsv(String linha) {
        String[] campos = linha.split(";", -1);

        return new Paciente(Integer.parseInt(campos[0]), campos[1],
                campos[2], campos[3], campos[4], campos[5], campos[6]);
    }
}