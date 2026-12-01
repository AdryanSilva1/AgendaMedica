package br.edu.infnet.repositorio;

import java.util.ArrayList;
import java.util.List;

public abstract class RepositorioCsv<T extends RegistroCsv> {

    private String caminho;
    private String cabecalho;

    public RepositorioCsv(String caminho, String cabecalho) {
        this.caminho = caminho;
        this.cabecalho = cabecalho;
    }

    protected abstract T deCsv(String linha);

    // Lista os registros do arquivo
    public List<T> listar() {
        List<T> registros = new ArrayList<>();
        List<String> linhas = CsvArquivo.ler(caminho);

        // Comeca na segunda linha para ignorar o cabecalho
        for (int i = 1; i < linhas.size(); i++) {
            if (!linhas.get(i).isBlank()) {
                registros.add(deCsv(linhas.get(i)));
            }
        }

        return registros;
    }

    // Busca um registro pelo ID
    public T buscarPorId(int id) {
        for (T registro : listar()) {
            if (registro.getId() == id) {
                return registro;
            }
        }

        return null;
    }

    // Salva todos os registros no arquivo
    public void salvarTodos(List<T> registros) {
        List<String> linhas = new ArrayList<>();
        linhas.add(cabecalho);

        for (T registro : registros) {
            linhas.add(registro.paraCsv());
        }

        CsvArquivo.escrever(caminho, linhas);
    }

    // Adiciona um novo registro
    public synchronized void adicionar(T registro) {
        if (buscarPorId(registro.getId()) != null) {
            throw new IllegalArgumentException("ID ja existente.");
        }

        List<T> registros = listar();
        registros.add(registro);
        salvarTodos(registros);
    }

    // Atualiza um registro existente
    public synchronized void atualizar(T registro) {
        List<T> registros = listar();

        for (int i = 0; i < registros.size(); i++) {
            if (registros.get(i).getId() == registro.getId()) {
                registros.set(i, registro);
                salvarTodos(registros);
                return;
            }
        }

        throw new IllegalArgumentException("Registro nao encontrado.");
    }

    // Remove um registro pelo ID
    public synchronized void remover(int id) {
        List<T> registros = listar();

        for (int i = registros.size() - 1; i >= 0; i--) {
            if (registros.get(i).getId() == id) {
                registros.remove(i);
            }
        }

        salvarTodos(registros);
    }

    // Gera o proximo ID
    public int proximoId() {
        int maiorId = 0;

        for (T registro : listar()) {
            if (registro.getId() > maiorId) {
                maiorId = registro.getId();
            }
        }

        return maiorId + 1;
    }
}