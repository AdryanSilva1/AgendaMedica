package br.edu.infnet.modelo;

public class Administrador extends Usuario {

    public Administrador(int id, String nome, String email, String senha, String telefone) {
        super(id, nome, email, senha, telefone);
    }

    // Converte os dados do administrador em uma linha do CSV
    @Override
    public String paraCsv() {
        return getId() + ";" + getNome() + ";" + getEmail() + ";"
                + getSenha() + ";" + getTelefone();
    }

    // Cria um administrador a partir de uma linha do CSV
    public static Administrador deCsv(String linha) {
        String[] campos = linha.split(";", -1);

        return new Administrador(Integer.parseInt(campos[0]),
                campos[1], campos[2], campos[3], campos[4]);
    }
}