package br.edu.infnet.repositorio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CsvArquivo {

    // Le as linhas de um arquivo CSV
    public static List<String> ler(String caminho) {
        Path arquivo = Path.of(caminho);

        try {
            if (!Files.exists(arquivo)) {
                return new ArrayList<>();
            }

            return Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (IOException erro) {
            throw new RuntimeException("Erro ao ler arquivo.", erro);
        }
    }

    // Salva as linhas em um arquivo CSV
    public static void escrever(String caminho, List<String> linhas) {
        Path arquivo = Path.of(caminho);

        try {
            if (arquivo.getParent() != null) {
                Files.createDirectories(arquivo.getParent());
            }

            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException erro) {
            throw new RuntimeException("Erro ao escrever arquivo.", erro);
        }
    }
}