package br.edu.infnet.modelo;

import br.edu.infnet.repositorio.RegistroCsv;
import com.fasterxml.jackson.annotation.JsonIgnore;

public abstract class Usuario implements RegistroCsv {

    private int id;
    private String nome;
    private String email;
    private String senha;
    private String telefone;

    public Usuario(int id, String nome, String email, String senha, String telefone) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.telefone = telefone;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    // Impede que a senha apareca nas respostas da API
    @JsonIgnore
    public String getSenha() {
        return senha;
    }

    public String getTelefone() {
        return telefone;
    }
}