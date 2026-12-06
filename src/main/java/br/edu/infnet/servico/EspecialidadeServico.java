package br.edu.infnet.servico;

import br.edu.infnet.modelo.Especialidade;
import br.edu.infnet.repositorio.EspecialidadeRepositorio;
import org.springframework.stereotype.Service;
import java.util.List;
import java.math.BigDecimal;

@Service
public class EspecialidadeServico {
    private EspecialidadeRepositorio repositorio = new EspecialidadeRepositorio();

    // Cadastro de especialidade
    public synchronized Especialidade cadastrar(String nome, String descricao) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome obrigatorio.");
        }

        nome = nome.trim();

        // Verifica se a especialidade ja existe
        for (Especialidade especialidade : repositorio.listar()) {
            if (especialidade.getNome().equalsIgnoreCase(nome)) {
                throw new IllegalArgumentException("Especialidade ja cadastrada.");
            }
        }

        if (descricao == null) {
            descricao = "";
        }

        if (nome.contains(";") || descricao.contains(";")
                || nome.contains("\n") || descricao.contains("\n")
                || nome.contains("\r") || descricao.contains("\r")) {
            throw new IllegalArgumentException("Caracteres invalidos.");
        }

        Especialidade especialidade = new Especialidade(
                repositorio.proximoId(), nome, descricao);

        repositorio.adicionar(especialidade);

        return especialidade;
    }

    // Lista as especialidades cadastradas
    public List<Especialidade> listar() {
        return repositorio.listar();
    }

    // Busca uma especialidade pelo ID
    public Especialidade buscarPorId(int id) {
        Especialidade especialidade = repositorio.buscarPorId(id);

        if (especialidade == null) {
            throw new IllegalArgumentException("Especialidade nao encontrada.");
        }

        return especialidade;
    }

    // Altera o valor da consulta da especialidade
    public synchronized Especialidade alterarPreco(int id, BigDecimal valor, boolean ativo) {

        if (valor == null || valor.signum() < 0) {
            throw new IllegalArgumentException("Valor invalido.");
        }

        Especialidade especialidade = buscarPorId(id);

        especialidade.setValorConsulta(valor);
        especialidade.setPrecoAtivo(ativo);

        repositorio.atualizar(especialidade);

        return especialidade;
    }

}