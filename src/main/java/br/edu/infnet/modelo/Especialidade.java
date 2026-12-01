package br.edu.infnet.modelo;

import br.edu.infnet.repositorio.RegistroCsv;

public class Especialidade implements RegistroCsv {

    private int id;
    private String nome;
    private String descricao;

    public Especialidade(int id, String nome, String descricao) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    // Converte a especialidade em uma linha do CSV
    @Override
    public String paraCsv() {
        return id + ";" + nome + ";" + descricao;
    }

    // Cria uma especialidade a partir de uma linha do CSV
    public static Especialidade deCsv(String linha) {
        String[] campos = linha.split(";", -1);

        return new Especialidade(Integer.parseInt(campos[0]), campos[1], campos[2]);
    }
}