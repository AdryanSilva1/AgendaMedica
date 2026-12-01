package br.edu.infnet.repositorio;

import br.edu.infnet.modelo.ItemPreco;

public class ItemPrecoRepositorio extends RepositorioCsv<ItemPreco> {

    public ItemPrecoRepositorio() {
        super("dados/precos.csv",
                "id;especialidadeId;tipo;nome;valor;ativo");
    }

    // Converte uma linha do CSV em um item de preco
    @Override
    protected ItemPreco deCsv(String linha) {
        return ItemPreco.deCsv(linha);
    }
}