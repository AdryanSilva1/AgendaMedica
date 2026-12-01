package br.edu.infnet.interfaceusuario;

import java.util.Scanner;
import java.util.Map;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class MenuMedico {

    private final Scanner teclado;
    private final ClienteApi api;

    public MenuMedico(Scanner teclado, ClienteApi api) {
        this.teclado = teclado;
        this.api = api;
    }

    public void abrir() {
        while (true) {
            System.out.println("\n===== MENU MEDICO =====");
            System.out.println("1 - Cadastrar disponibilidade");
            System.out.println("2 - Meus horarios");
            System.out.println("3 - Bloquear horario");
            System.out.println("4 - Desbloquear horario");
            System.out.println("5 - Minha agenda");
            System.out.println("6 - Registrar atendimento");
            System.out.println("7 - Minhas horas trabalhadas");
            System.out.println("8 - Sair da conta");

            String opcao = ler("Escolha uma opcao");

            try {
                switch (opcao) {
                    case "1":
                        cadastrarDisponibilidade();
                        break;

                    case "2":
                        meusHorarios();
                        break;

                    case "3":
                        bloquear();
                        break;

                    case "4":
                        desbloquear();
                        break;

                    case "5":
                        consultarAgenda();
                        break;

                    case "6":
                        registrarAtendimento();
                        break;

                    case "7":
                        consultarHoras();
                        break;

                    case "8":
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

    // Le a data no formato brasileiro
    private String lerData(String mensagem, boolean opcional) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        while (true) {
            String data = ler(mensagem);

            if (data.isEmpty() && opcional) {
                return "";
            }

            try {
                return LocalDate.parse(data, formato).toString();
            } catch (Exception erro) {
                System.out.println("Data invalida. Utilize DD/MM/AAAA.");
            }
        }
    }

    // Aceita horarios como 9, 9:30 ou 09:30
    private LocalTime lerHora(String mensagem) {
        while (true) {
            String hora = ler(mensagem);

            if (!hora.contains(":")) {
                hora += ":00";
            }

            if (hora.length() == 4) {
                hora = "0" + hora;
            }

            try {
                return LocalTime.parse(hora);
            } catch (Exception erro) {
                System.out.println("Horario invalido.");
            }
        }
    }

    private String periodo() {
        while (true) {
            String inicio = lerData("Data inicial (DD/MM/AAAA, opcional)", true);
            String fim = lerData("Data final (DD/MM/AAAA, opcional)", true);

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

    // Cadastra os horarios de atendimento
    private void cadastrarDisponibilidade() throws Exception {
        String data = lerData("Data (DD/MM/AAAA)", false);

        LocalTime inicio = lerHora("Horario inicial");
        LocalTime fim = lerHora("Horario final");

        if (!fim.isAfter(inicio)) {
            System.out.println("O horario final deve ser maior que o inicial.");
            return;
        }

        int duracao = numero("Duracao da consulta em minutos");
        long minutosDisponiveis = Duration.between(inicio, fim).toMinutes();

        if (duracao <= 0 || duracao > minutosDisponiveis) {
            System.out.println("Duracao invalida.");
            return;
        }

        Map<String, Object> dados = api.dados(
                "data", data,
                "inicio", inicio.toString(),
                "fim", fim.toString(),
                "duracao", duracao);

        api.mostrar(api.enviar("/disponibilidades", dados));
    }

    private void meusHorarios() throws Exception {
        api.mostrar(api.consultar("/meus-horarios"));
    }

    private void bloquear() throws Exception {
        meusHorarios();

        int id = numero("ID do horario que deseja bloquear");

        api.mostrar(api.enviar("/horarios/" + id + "/bloquear", null));
    }

    private void desbloquear() throws Exception {
        meusHorarios();

        int id = numero("ID do horario que deseja desbloquear");

        api.mostrar(api.enviar("/horarios/" + id + "/desbloquear", null));
    }

    private void consultarAgenda() throws Exception {
        String rota = "/consultas?" + periodo();

        api.mostrar(api.consultar(rota));
    }

    // Registra a presenca ou falta do paciente
    private void registrarAtendimento() throws Exception {
        api.mostrar(api.consultar("/consultas"));

        int id = numero("ID da consulta");
        String resposta = ler("Paciente compareceu? (S/N)");

        boolean presente;
        int minutos = 0;
        String observacoes = "";

        if (resposta.equalsIgnoreCase("S")) {
            presente = true;
            minutos = numero("Duracao do atendimento em minutos");

            if (minutos <= 0) {
                System.out.println("Duracao invalida.");
                return;
            }

            observacoes = ler("Observacoes");

        } else if (resposta.equalsIgnoreCase("N")) {
            presente = false;

        } else {
            System.out.println("Resposta invalida.");
            return;
        }

        Map<String, Object> dados = api.dados(
                "presente", presente,
                "minutos", minutos,
                "observacoes", observacoes);

        api.mostrar(api.enviar("/consultas/" + id + "/atendimento", dados));
    }

    private void consultarHoras() throws Exception {
        String rota = "/indicadores?" + periodo();

        api.mostrar(api.consultar(rota));
    }
}