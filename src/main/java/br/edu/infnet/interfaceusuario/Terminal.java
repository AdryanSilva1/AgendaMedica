package br.edu.infnet.interfaceusuario;

import java.util.Scanner;
import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;

public class Terminal {

    private final Scanner teclado = new Scanner(System.in);
    private final ClienteApi api = new ClienteApi();

    public static void main(String[] args) {
        Terminal terminal = new Terminal();
        terminal.iniciar();
    }

    public void iniciar() {
        while (true) {
            try {
                JsonNode resposta = api.consultar("/administradores/existe");
                boolean existeAdministrador = resposta.get("existe").asBoolean();

                System.out.println("\n===== AGENDA MEDICA =====");
                System.out.println("1 - Entrar");
                System.out.println("2 - Cadastrar paciente");

                if (!existeAdministrador) {
                    System.out.println("3 - Criar primeiro administrador");
                }

                System.out.println("0 - Encerrar");

                String opcao = ler("Escolha uma opcao");

                if (opcao.equals("1")) {
                    entrar();
                } else if (opcao.equals("2")) {
                    cadastrarPaciente();
                } else if (opcao.equals("3") && !existeAdministrador) {
                    cadastrarAdministrador();
                } else if (opcao.equals("0")) {
                    System.out.println("Sistema encerrado.");
                    teclado.close();
                    return;
                } else {
                    System.out.println("Opcao invalida.");
                }

            } catch (Exception erro) {
                System.out.println("Erro: " + erro.getMessage());
                System.out.println("Pressione Enter para tentar novamente.");
                teclado.nextLine();
            }
        }
    }

    private String ler(String mensagem) {
        System.out.print(mensagem + ": ");
        return teclado.nextLine().trim();
    }

    // Realiza o login e abre o menu do usuario
    private void entrar() throws Exception {
        System.out.println("\n===== LOGIN =====");
        System.out.println("1 - Paciente");
        System.out.println("2 - Medico");
        System.out.println("3 - Administrador");

        String opcao = ler("Escolha seu perfil");
        String perfil;

        if (opcao.equals("1")) {
            perfil = "PACIENTE";
        } else if (opcao.equals("2")) {
            perfil = "MEDICO";
        } else if (opcao.equals("3")) {
            perfil = "ADMINISTRADOR";
        } else {
            System.out.println("Perfil invalido.");
            return;
        }

        String email = ler("Email");
        String senha = ler("Senha");

        Map<String, Object> dados = api.dados(
                "perfil", perfil,
                "email", email,
                "senha", senha);

        JsonNode resposta = api.enviar("/login", dados);

        String token = resposta.get("token").asText();
        String nome = resposta.get("nome").asText();
        perfil = resposta.get("perfil").asText();

        api.setToken(token);

        System.out.println("\nLogin realizado com sucesso.");
        System.out.println("Bem-vindo, " + nome + "!");

        if (perfil.equals("PACIENTE")) {
            MenuPaciente menu = new MenuPaciente(teclado, api);
            menu.abrir();
        } else if (perfil.equals("MEDICO")) {
            MenuMedico menu = new MenuMedico(teclado, api);
            menu.abrir();
        } else if (perfil.equals("ADMINISTRADOR")) {
            MenuAdministrador menu = new MenuAdministrador(teclado, api);
            menu.abrir();
        }

        api.limparToken();
    }

    // Cadastro de um novo paciente
    private void cadastrarPaciente() throws Exception {
        System.out.println("\n===== CADASTRO DE PACIENTE =====");

        String nome = ler("Nome");
        String email = ler("Email");
        String senha = ler("Senha");
        String telefone = ler("Telefone");
        String cpf = ler("CPF");
        String dataNascimento = ler("Data de nascimento (AAAA-MM-DD)");

        Map<String, Object> dados = api.dados(
                "nome", nome,
                "email", email,
                "senha", senha,
                "telefone", telefone,
                "cpf", cpf,
                "dataNascimento", dataNascimento);

        api.mostrar(api.enviar("/pacientes", dados));

        System.out.println("Paciente cadastrado com sucesso.");
    }

    // Cria o primeiro administrador do sistema
    private void cadastrarAdministrador() throws Exception {
        System.out.println("\n===== CADASTRO DE ADMINISTRADOR =====");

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

        System.out.println("Administrador cadastrado com sucesso.");
    }
}