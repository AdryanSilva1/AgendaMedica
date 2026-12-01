package br.edu.infnet.interfaceusuario;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.HashMap;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

public class ClienteApi {

    private final String endereco = "http://localhost:8080/api";
    private final HttpClient cliente = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    private String token = "";

    public void setToken(String token) {
        this.token = token;
    }

    public void limparToken() {
        token = "";
    }

    // Organiza os dados enviados para a API
    public Map<String, Object> dados(Object... valores) {
        Map<String, Object> mapa = new HashMap<>();

        for (int i = 0; i < valores.length; i += 2) {
            mapa.put((String) valores[i], valores[i + 1]);
        }

        return mapa;
    }

    // Envia uma requisicao ao servidor
    public JsonNode chamar(String metodo, String rota, Object corpo) throws Exception {
        HttpRequest.Builder pedido = HttpRequest.newBuilder();
        pedido.uri(URI.create(endereco + rota));
        pedido.header("Content-Type", "application/json");
        pedido.header("X-Token", token);

        if (corpo == null) {
            pedido.method(metodo, HttpRequest.BodyPublishers.noBody());
        } else {
            String texto = json.writeValueAsString(corpo);
            pedido.method(metodo, HttpRequest.BodyPublishers.ofString(texto));
        }

        HttpResponse<String> resposta = cliente.send(
                pedido.build(), HttpResponse.BodyHandlers.ofString());

        int status = resposta.statusCode();
        JsonNode conteudo = json.createObjectNode();

        if (!resposta.body().isBlank()) {
            conteudo = json.readTree(resposta.body());
        }

        if (status >= 400) {
            System.out.println("HTTP " + status);
            System.out.println(conteudo);

            if (status == 401 && !rota.equals("/login")) {
                limparToken();
            }

            throw new IllegalArgumentException("Operacao recusada.");
        }

        return conteudo;
    }

    // Consulta informacoes
    public JsonNode consultar(String rota) throws Exception {
        return chamar("GET", rota, null);
    }

    // Envia informacoes
    public JsonNode enviar(String rota, Object dados) throws Exception {
        return chamar("POST", rota, dados);
    }

    // Atualiza informacoes
    public JsonNode atualizar(String rota, Object dados) throws Exception {
        return chamar("PUT", rota, dados);
    }

    // Exibe o resultado da requisicao
    public void mostrar(JsonNode conteudo) {
        System.out.println(conteudo.toPrettyString());
    }
}