package br.edu.infnet.controlador;

import br.edu.infnet.modelo.Usuario;
import br.edu.infnet.servico.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api")
public class AutenticacaoControlador {

    private final PacienteServico pacientes;
    private final MedicoServico medicos;
    private final AdministradorServico administradores;
    private final Map<String, Sessao> sessoes = new ConcurrentHashMap<>();

    public record Sessao(int id, String perfil) {}
    public record Login(String perfil, String email, String senha) {}

    public AutenticacaoControlador(PacienteServico pacientes, MedicoServico medicos,
                                   AdministradorServico administradores) {
        this.pacientes = pacientes;
        this.medicos = medicos;
        this.administradores = administradores;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Login dados) {
        List<? extends Usuario> usuarios = List.of();

        if ("PACIENTE".equals(dados.perfil())) {
            usuarios = pacientes.listar();
        } else if ("MEDICO".equals(dados.perfil())) {
            usuarios = medicos.listar();
        } else if ("ADMINISTRADOR".equals(dados.perfil())) {
            usuarios = administradores.listar();
        }

        for (Usuario usuario : usuarios) {
            if (usuario.getEmail().equalsIgnoreCase(dados.email())
                    && Senhas.conferir(dados.senha(), usuario.getSenha())) {
                String token = UUID.randomUUID().toString();
                sessoes.put(token, new Sessao(usuario.getId(), dados.perfil()));

                return Map.of("token", token, "perfil", dados.perfil(),
                        "nome", usuario.getNome());
            }
        }

        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais invalidas.");
    }

    @PostMapping("/logout")
    public void logout(@RequestHeader("X-Token") String token) {
        sessoes.remove(token);
    }

    // Verifica se o usuario esta conectado e possui permissao
    public Sessao exigir(String token, String... perfis) {
        Sessao sessao = null;

        if (token != null) {
            sessao = sessoes.get(token);
        }

        if (sessao == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Faca login.");
        }

        for (String perfil : perfis) {
            if (sessao.perfil().equals(perfil)) {
                return sessao;
            }
        }

        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Sem permissao.");
    }
}