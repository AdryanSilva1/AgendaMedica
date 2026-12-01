package br.edu.infnet.repositorio;

public interface RegistroCsv {

    // Retorna o ID do registro
    int getId();

    // Converte o registro em uma linha do CSV
    String paraCsv();
}