package br.edu.infnet.servico;

import br.edu.infnet.modelo.Administrador;
import br.edu.infnet.repositorio.AdministradorRepositorio;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AdministradorServico {

    private AdministradorRepositorio repositorio = new AdministradorRepositorio();

    // Cadastro de administrador
    public synchronized Administrador cadastrar(String nome, String email, String senha, String telefone) {
        String[] campos = {nome, email, senha, telefone};

        for (String campo : campos) {
            if (campo == null || campo.isBlank()) {
                throw new IllegalArgumentException("Todos os campos sao obrigatorios.");
            }

            if (campo.contains(";") || campo.contains("\n") || campo.contains("\r")) {
                throw new IllegalArgumentException("Caracteres invalidos.");
            }
        }

        email = email.trim();

        // Verifica se o email ja esta cadastrado
        for (Administrador administrador : repositorio.listar()) {
            if (administrador.getEmail().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException("Email ja cadastrado.");
            }
        }

        Administrador administrador = new Administrador(
                repositorio.proximoId(), nome, email, Senhas.gerar(senha), telefone);

        repositorio.adicionar(administrador);

        return administrador;
    }

    // Lista os administradores cadastrados
    public List<Administrador> listar() {
        return repositorio.listar();
    }

    // Busca um administrador pelo ID
    public Administrador buscarPorId(int id) {
        Administrador administrador = repositorio.buscarPorId(id);

        if (administrador == null) {
            throw new IllegalArgumentException("Administrador nao encontrado.");
        }

        return administrador;
    }
}