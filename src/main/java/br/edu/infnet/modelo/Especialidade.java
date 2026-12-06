package br.edu.infnet.modelo;

import br.edu.infnet.repositorio.RegistroCsv;
import java.math.BigDecimal;

public class Especialidade implements RegistroCsv {

    private int id;
    private String nome;
    private String descricao;
    private BigDecimal valorConsulta;
    private boolean precoAtivo;

    public Especialidade(int id, String nome, String descricao) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.valorConsulta = BigDecimal.ZERO;
        this.precoAtivo = false;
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

    public BigDecimal getValorConsulta() {
        return valorConsulta;
    }

    public boolean isPrecoAtivo() {
        return precoAtivo;
    }

    public void setValorConsulta(BigDecimal valorConsulta) {
        this.valorConsulta = valorConsulta;
    }

    public void setPrecoAtivo(boolean precoAtivo) {
        this.precoAtivo = precoAtivo;
    }

    // Converte a especialidade em uma linha do CSV
    @Override
    public String paraCsv() {
        return id + ";" + nome + ";" + descricao
                + ";" + valorConsulta + ";" + precoAtivo;
    }

    // Cria uma especialidade a partir de uma linha do CSV
    public static Especialidade deCsv(String linha) {
        String[] campos = linha.split(";", -1);

        Especialidade especialidade = new Especialidade(
                Integer.parseInt(campos[0]),
                campos[1],
                campos[2]
        );

        especialidade.setValorConsulta(new BigDecimal(campos[3]));
        especialidade.setPrecoAtivo(Boolean.parseBoolean(campos[4]));

        return especialidade;
    }
}