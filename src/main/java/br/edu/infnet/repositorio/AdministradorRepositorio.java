package br.edu.infnet.repositorio;

import br.edu.infnet.modelo.Administrador;

public class AdministradorRepositorio extends RepositorioCsv<Administrador> {

    public AdministradorRepositorio() {
        super("dados/administradores.csv", "id;nome;email;senha;telefone");
    }

    // Converte uma linha do CSV em um administrador
    @Override
    protected Administrador deCsv(String linha) {
        return Administrador.deCsv(linha);
    }
}