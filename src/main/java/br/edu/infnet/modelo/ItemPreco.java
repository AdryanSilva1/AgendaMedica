package br.edu.infnet.modelo;

import java.math.BigDecimal;
import br.edu.infnet.repositorio.RegistroCsv;

public class ItemPreco implements RegistroCsv {

    private int id;
    private Integer especialidadeId;
    private String tipo;
    private String nome;
    private BigDecimal valor;
    private boolean ativo;

    public ItemPreco(int id, Integer especialidadeId, String tipo,
                     String nome, BigDecimal valor) {
        this.id = id;
        this.especialidadeId = especialidadeId;
        this.tipo = tipo;
        this.nome = nome;
        this.valor = valor;
        this.ativo = true;
    }

    public int getId() {
        return id;
    }

    public Integer getEspecialidadeId() {
        return especialidadeId;
    }

    public String getTipo() {
        return tipo;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void alterarValor(BigDecimal valor) {
        this.valor = valor;
    }

    public void ativar() {
        ativo = true;
    }

    public void desativar() {
        ativo = false;
    }

    // Converte os dados do preco em uma linha do CSV
    @Override
    public String paraCsv() {
        String especialidade = "";

        if (especialidadeId != null) {
            especialidade = especialidadeId.toString();
        }

        return id + ";" + especialidade + ";" + tipo + ";"
                + nome + ";" + valor + ";" + ativo;
    }

    // Cria um item de preco a partir de uma linha do CSV
    public static ItemPreco deCsv(String linha) {
        String[] campos = linha.split(";", -1);
        Integer especialidadeId = null;

        if (!campos[1].isEmpty()) {
            especialidadeId = Integer.parseInt(campos[1]);
        }

        ItemPreco item = new ItemPreco(Integer.parseInt(campos[0]),
                especialidadeId, campos[2], campos[3], new BigDecimal(campos[4]));

        item.ativo = Boolean.parseBoolean(campos[5]);

        return item;
    }
}