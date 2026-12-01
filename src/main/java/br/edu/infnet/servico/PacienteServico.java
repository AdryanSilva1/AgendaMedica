package br.edu.infnet.servico;

import br.edu.infnet.modelo.Paciente;
import br.edu.infnet.repositorio.PacienteRepositorio;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PacienteServico {
    private PacienteRepositorio repositorio = new PacienteRepositorio();

    // Cadastro de paciente
    public synchronized Paciente cadastrar(String nome, String email, String senha, String telefone, String cpf, String dataNascimento) {

        String[] campos = {nome, email, senha, telefone, cpf, dataNascimento};

        for (String campo : campos) {
            if (campo == null || campo.isBlank()) {
                throw new IllegalArgumentException("Todos os campos sao obrigatorios.");
            }

            if (campo.contains(";") || campo.contains("\n") || campo.contains("\r")) {
                throw new IllegalArgumentException("Caracteres invalidos.");
            }
        }

        email = email.trim();
        cpf = cpf.replace(".", "").replace("-", "").trim();

        if (!cpf.matches("[0-9]{11}")) {
            throw new IllegalArgumentException("CPF invalido.");
        }

        // Verifica se o CPF ou email ja esta cadastrado
        for (Paciente paciente : repositorio.listar()) {
            if (paciente.getCpf().equals(cpf)) {
                throw new IllegalArgumentException("CPF ja cadastrado.");
            }

            if (paciente.getEmail().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException("Email ja cadastrado.");
            }
        }

        Paciente paciente = new Paciente(
                repositorio.proximoId(), nome, email,
                Senhas.gerar(senha), telefone, cpf, dataNascimento);

        repositorio.adicionar(paciente);

        return paciente;
    }

    // Lista os pacientes cadastrados
    public List<Paciente> listar() {
        return repositorio.listar();
    }

    // Busca um paciente pelo ID
    public Paciente buscarPorId(int id) {
        Paciente paciente = repositorio.buscarPorId(id);

        if (paciente == null) {
            throw new IllegalArgumentException("Paciente nao encontrado.");
        }

        return paciente;
    }
}