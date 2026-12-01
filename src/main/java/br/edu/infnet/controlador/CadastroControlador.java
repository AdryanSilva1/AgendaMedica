package br.edu.infnet.controlador;

import br.edu.infnet.modelo.Administrador;
import br.edu.infnet.modelo.Paciente;
import br.edu.infnet.modelo.Medico;
import br.edu.infnet.modelo.Especialidade;
import br.edu.infnet.modelo.ItemPreco;
import br.edu.infnet.servico.AdministradorServico;
import br.edu.infnet.servico.PacienteServico;
import br.edu.infnet.servico.MedicoServico;
import br.edu.infnet.servico.EspecialidadeServico;
import br.edu.infnet.servico.AgendaServico;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api")
public class CadastroControlador {

    private final PacienteServico pacientes;
    private final MedicoServico medicos;
    private final AdministradorServico administradores;
    private final EspecialidadeServico especialidades;
    private final AgendaServico agenda;
    private final AutenticacaoControlador autenticacao;

    public CadastroControlador(PacienteServico pacientes, MedicoServico medicos,
                               AdministradorServico administradores, EspecialidadeServico especialidades,
                               AgendaServico agenda, AutenticacaoControlador autenticacao) {
        this.pacientes = pacientes;
        this.medicos = medicos;
        this.administradores = administradores;
        this.especialidades = especialidades;
        this.agenda = agenda;
        this.autenticacao = autenticacao;
    }

    public record Cadastro(String nome, String email, String senha,
                           String telefone, String cpf, String dataNascimento,
                           String crm, List<Integer> especialidadeIds) {}

    public record EspecialidadeDados(String nome, String descricao, BigDecimal valor) {}

    public record Preco(Integer especialidadeId, String tipo,
                        String nome, BigDecimal valor, boolean ativo) {}

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> erro(IllegalArgumentException erro) {
        return Map.of("erro", erro.getMessage());
    }

    // Cadastro de paciente
    @PostMapping("/pacientes")
    public Paciente paciente(@RequestBody Cadastro dados) {
        return pacientes.cadastrar(dados.nome(), dados.email(), dados.senha(),
                dados.telefone(), dados.cpf(), dados.dataNascimento());
    }

    // Verifica se existe algum administrador
    @GetMapping("/administradores/existe")
    public Map<String, Boolean> existeAdministrador() {
        boolean existe = !administradores.listar().isEmpty();
        return Map.of("existe", existe);
    }

    // Cadastro de administrador
    @PostMapping("/administradores")
    public synchronized Administrador administrador(
            @RequestHeader(value = "X-Token", required = false) String token,
            @RequestBody Cadastro dados) {

        if (!administradores.listar().isEmpty()) {
            autenticacao.exigir(token, "ADMINISTRADOR");
        }

        return administradores.cadastrar(dados.nome(), dados.email(),
                dados.senha(), dados.telefone());
    }

    // Cadastro de medico
    @PostMapping("/medicos")
    public Medico medico(@RequestHeader("X-Token") String token,
                         @RequestBody Cadastro dados) {
        autenticacao.exigir(token, "ADMINISTRADOR");

        return medicos.cadastrar(dados.nome(), dados.email(), dados.senha(),
                dados.telefone(), dados.crm(), dados.especialidadeIds());
    }

    // Lista os medicos cadastrados
    @GetMapping("/medicos")
    public List<Map<String, Object>> medicos() {
        List<Map<String, Object>> lista = new ArrayList<>();

        for (Medico medico : medicos.listar()) {
            List<Especialidade> listaEspecialidades = new ArrayList<>();

            for (Especialidade especialidade : medico.getEspecialidades()) {
                Especialidade encontrada = especialidades.buscarPorId(especialidade.getId());
                listaEspecialidades.add(encontrada);
            }

            Map<String, Object> dados = new HashMap<>();
            dados.put("id", medico.getId());
            dados.put("nome", medico.getNome());
            dados.put("crm", medico.getCrm());
            dados.put("especialidades", listaEspecialidades);

            lista.add(dados);
        }

        return lista;
    }

    // Cadastra a especialidade e o valor da consulta
    @PostMapping("/especialidades")
    public synchronized Especialidade especialidade(
            @RequestHeader("X-Token") String token,
            @RequestBody EspecialidadeDados dados) {
        autenticacao.exigir(token, "ADMINISTRADOR");

        BigDecimal valor = dados.valor();

        if (valor == null) {
            throw new IllegalArgumentException("Valor invalido.");
        }

        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor invalido.");
        }

        Especialidade especialidade = especialidades.cadastrar(dados.nome(), dados.descricao());

        agenda.cadastrarPreco(especialidade.getId(), "CONSULTA",
                especialidade.getNome(), valor);

        return especialidade;
    }

    @GetMapping("/especialidades")
    public List<Especialidade> especialidades() {
        return especialidades.listar();
    }

    // Consulta os precos ativos
    @GetMapping("/precos")
    public List<ItemPreco> precos() {
        return agenda.precos(false);
    }

    // Consulta todos os precos
    @GetMapping("/precos/todos")
    public List<ItemPreco> todosPrecos(@RequestHeader("X-Token") String token) {
        autenticacao.exigir(token, "ADMINISTRADOR");
        return agenda.precos(true);
    }

    // Cadastro de preco
    @PostMapping("/precos")
    public ItemPreco preco(@RequestHeader("X-Token") String token,
                           @RequestBody Preco dados) {
        autenticacao.exigir(token, "ADMINISTRADOR");

        return agenda.cadastrarPreco(dados.especialidadeId(),
                dados.tipo(), dados.nome(), dados.valor());
    }

    // Altera o valor e o status do preco
    @PutMapping("/precos/{id}")
    public ItemPreco alterarPreco(@RequestHeader("X-Token") String token,
                                  @PathVariable int id, @RequestBody Preco dados) {
        autenticacao.exigir(token, "ADMINISTRADOR");
        return agenda.alterarPreco(id, dados.valor(), dados.ativo());
    }
}