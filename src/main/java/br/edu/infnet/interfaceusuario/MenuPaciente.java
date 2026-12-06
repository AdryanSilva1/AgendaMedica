package br.edu.infnet.interfaceusuario;

import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Map;

public class MenuPaciente {

    private final Scanner teclado;
    private final ClienteApi api;

    public MenuPaciente(Scanner teclado, ClienteApi api) {
        this.teclado = teclado;
        this.api = api;
    }

    public void abrir() {
        while (true) {
            System.out.println("\n===== MENU PACIENTE =====");
            System.out.println("1 - Consultar especialidades");
            System.out.println("2 - Consultar medicos");
            System.out.println("3 - Consultar precos");
            System.out.println("4 - Buscar horarios disponiveis");
            System.out.println("5 - Agendar consulta");
            System.out.println("6 - Minhas consultas");
            System.out.println("7 - Cancelar consulta");
            System.out.println("8 - Reagendar consulta");
            System.out.println("9 - Sair da conta");

            String opcao = ler("Escolha uma opcao");

            try {
                switch (opcao) {
                    case "1":
                        api.mostrar(api.consultar("/especialidades"));
                        break;

                    case "2":
                        api.mostrar(api.consultar("/medicos"));
                        break;

                    case "3":
                        api.mostrar(api.consultar("/precos"));
                        break;

                    case "4":
                        buscarHorarios();
                        break;

                    case "5":
                        agendar();
                        break;

                    case "6":
                        consultarConsultas();
                        break;

                    case "7":
                        cancelar();
                        break;

                    case "8":
                        reagendar();
                        break;

                    case "9":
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

    // Solicita um numero inteiro
    private int numero(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(ler(mensagem));
            } catch (NumberFormatException erro) {
                System.out.println("Digite um numero valido.");
            }
        }
    }

    // Converte a data para o formato utilizado pela API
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
            } catch (DateTimeParseException erro) {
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

    // Busca os horarios livres
    private void buscarHorarios() throws Exception {
        api.mostrar(api.consultar("/especialidades"));
        api.mostrar(api.consultar("/medicos"));

        String medico = ler("ID do medico (opcional)");
        String especialidade = ler("ID da especialidade (opcional)");

        String rota = "/horarios?";

        if (!medico.isEmpty()) {
            rota += "&medico=" + Integer.parseInt(medico);
        }

        if (!especialidade.isEmpty()) {
            rota += "&especialidade=" + Integer.parseInt(especialidade);
        }

        rota += periodo();

        api.mostrar(api.consultar(rota));
    }

    // Agenda uma primeira consulta ou retorno
    private void agendar() throws Exception {
        buscarHorarios();

        int horarioId = numero("ID do horario");

        System.out.println("1 - Primeira consulta");
        System.out.println("2 - Retorno");

        int opcao = numero("Tipo de consulta");

        String tipo;
        Integer especialidadeId = null;

        if (opcao == 1) {
            tipo = "PRIMEIRA";

            api.mostrar(api.consultar("/precos"));
            especialidadeId = numero("ID da especialidade");

        } else if (opcao == 2) {
            tipo = "RETORNO";

        } else {
            System.out.println("Tipo de consulta invalido.");
            return;
        }

        Map<String, Object> dados = api.dados(
                "horarioId", horarioId,
                "tipo", tipo,
                "especialidadeId", especialidadeId);

        api.mostrar(api.enviar("/consultas", dados));
    }

    // Consulta os agendamentos do paciente
    private void consultarConsultas() throws Exception {
        String rota = "/consultas?" + periodo();
        api.mostrar(api.consultar(rota));
    }

    private void cancelar() throws Exception {
        api.mostrar(api.consultar("/consultas"));

        int id = numero("ID da consulta");

        api.mostrar(api.enviar("/consultas/" + id + "/cancelar", null));
    }

    private void reagendar() throws Exception {
        api.mostrar(api.consultar("/consultas"));

        int id = numero("ID da consulta");

        buscarHorarios();

        int horarioId = numero("ID do novo horario");

        Map<String, Object> dados = api.dados("horarioId", horarioId);

        api.mostrar(api.enviar("/consultas/" + id + "/reagendar", dados));
    }
}