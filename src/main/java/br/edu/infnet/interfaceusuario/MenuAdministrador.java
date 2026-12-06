package br.edu.infnet.interfaceusuario;

import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class MenuAdministrador {

    private final Scanner teclado;
    private final ClienteApi api;

    public MenuAdministrador(Scanner teclado, ClienteApi api) {
        this.teclado = teclado;
        this.api = api;
    }

    public void abrir() {
        while (true) {
            System.out.println("\n===== MENU ADMINISTRADOR =====");
            System.out.println("1 - Cadastrar administrador");
            System.out.println("2 - Cadastrar especialidade e preco");
            System.out.println("3 - Cadastrar medico");
            System.out.println("4 - Consultar especialidades");
            System.out.println("5 - Consultar medicos");
            System.out.println("6 - Consultar precos");
            System.out.println("7 - Alterar preco de especialidade");
            System.out.println("8 - Consultar agendamentos");
            System.out.println("9 - Consultar indicadores");
            System.out.println("10 - Sair da conta");

            String opcao = ler("Escolha uma opcao");

            try {
                switch (opcao) {
                    case "1":
                        cadastrarAdministrador();
                        break;

                    case "2":
                        cadastrarEspecialidade();
                        break;

                    case "3":
                        cadastrarMedico();
                        break;

                    case "4":
                        api.mostrar(api.consultar("/especialidades"));
                        break;

                    case "5":
                        api.mostrar(api.consultar("/medicos"));
                        break;

                    case "6":
                        api.mostrar(api.consultar("/precos/todos"));
                        break;

                    case "7":
                        alterarPreco();
                        break;

                    case "8":
                        consultarAgendamentos();
                        break;

                    case "9":
                        consultarIndicadores();
                        break;

                    case "10":
                        api.enviar("/logout", null);
                        api.limparToken();
                        System.out.println("Sessao encerrada.");
                        return;

                    default:
                        System.out.println("Opcao invalida.");
                }
            } catch (Exception erro) {
                System.out.println("Erro: " + erro.getMessage());
            }
        }
    }

    private String ler(String mensagem) {
        System.out.print(mensagem + ": ");
        return teclado.nextLine().trim();
    }

    private int numero(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(ler(mensagem));
            } catch (NumberFormatException erro) {
                System.out.println("Digite um numero valido.");
            }
        }
    }

    // Le um valor monetario
    private BigDecimal lerValor(String mensagem) {
        while (true) {
            try {
                String texto = ler(mensagem);
                texto = texto.replace(",", ".");

                BigDecimal valor = new BigDecimal(texto);

                if (valor.compareTo(BigDecimal.ZERO) >= 0) {
                    return valor;
                }

                System.out.println("O valor nao pode ser negativo.");

            } catch (NumberFormatException erro) {
                System.out.println("Digite um valor valido.");
            }
        }
    }

    private String lerData(String mensagem) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        while (true) {
            String data = ler(mensagem);

            if (data.isEmpty()) {
                return "";
            }

            try {
                return LocalDate.parse(data, formato).toString();
            } catch (Exception erro) {
                System.out.println("Data invalida. Utilize DD/MM/AAAA.");
            }
        }
    }

    private String periodo() {
        while (true) {
            String inicio = lerData("Data inicial (DD/MM/AAAA, opcional)");
            String fim = lerData("Data final (DD/MM/AAAA, opcional)");

            if (!inicio.isEmpty() && !fim.isEmpty()) {
                if (LocalDate.parse(fim).isBefore(LocalDate.parse(inicio))) {
                    System.out.println("Periodo invalido.");
                    continue;
                }
            }

            String filtro = "";

            if (!inicio.isEmpty()) {
                filtro += "&inicio=" + inicio;
            }

            if (!fim.isEmpty()) {
                filtro += "&fim=" + fim;
            }

            return filtro;
        }
    }

    // Cadastro de administrador
    private void cadastrarAdministrador() throws Exception {
        String nome = ler("Nome");
        String email = ler("Email");
        String senha = ler("Senha");
        String telefone = ler("Telefone");

        Map<String, Object> dados = api.dados(
                "nome", nome,
                "email", email,
                "senha", senha,
                "telefone", telefone);

        api.mostrar(api.enviar("/administradores", dados));
    }

    // Cadastro de especialidade e valor da consulta
    private void cadastrarEspecialidade() throws Exception {
        String nome = ler("Nome da especialidade");
        String descricao = ler("Descricao");
        BigDecimal valor = lerValor("Valor da consulta");

        Map<String, Object> dados = api.dados(
                "nome", nome,
                "descricao", descricao,
                "valor", valor);

        api.mostrar(api.enviar("/especialidades", dados));
    }

    // Cadastro de medico
    private void cadastrarMedico() throws Exception {
        String nome = ler("Nome");
        String email = ler("Email");
        String senha = ler("Senha");
        String telefone = ler("Telefone");
        String crm = ler("CRM");

        api.mostrar(api.consultar("/especialidades"));

        List<Integer> especialidadeIds = new ArrayList<>();

        while (true) {
            int id = numero("ID da especialidade (0 para finalizar)");

            if (id == 0) {
                break;
            }

            if (!especialidadeIds.contains(id)) {
                especialidadeIds.add(id);
            }
        }

        if (especialidadeIds.isEmpty()) {
            System.out.println("Selecione pelo menos uma especialidade.");
            return;
        }

        Map<String, Object> dados = api.dados(
                "nome", nome,
                "email", email,
                "senha", senha,
                "telefone", telefone,
                "crm", crm,
                "especialidadeIds", especialidadeIds);

        api.mostrar(api.enviar("/medicos", dados));
    }

    // Altera o preco de uma consulta
    private void alterarPreco() throws Exception {
        api.mostrar(api.consultar("/precos/todos"));

        int id = numero("ID da especialidade");
        BigDecimal valor = lerValor("Novo valor");

        String resposta = ler("Manter preco ativo? (S/N)");
        boolean ativo;

        if (resposta.equalsIgnoreCase("S")) {
            ativo = true;
        } else if (resposta.equalsIgnoreCase("N")) {
            ativo = false;
        } else {
            System.out.println("Resposta invalida.");
            return;
        }

        Map<String, Object> dados = api.dados(
                "valor", valor,
                "ativo", ativo);

        api.mostrar(api.atualizar("/precos/" + id, dados));
    }

    // Consulta os agendamentos
    private void consultarAgendamentos() throws Exception {
        String rota = "/consultas?" + periodo();

        api.mostrar(api.consultar(rota));
    }

    // Consulta os indicadores gerais ou de um medico
    private void consultarIndicadores() throws Exception {
        api.mostrar(api.consultar("/medicos"));

        String medico = ler("ID do medico (opcional)");
        String rota = "/indicadores?";

        if (!medico.isEmpty()) {
            rota += "&medico=" + Integer.parseInt(medico);
        }

        rota += periodo();

        api.mostrar(api.consultar(rota));
    }
}