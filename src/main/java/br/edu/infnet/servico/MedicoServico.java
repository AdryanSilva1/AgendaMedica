package br.edu.infnet.servico;

import br.edu.infnet.modelo.Medico;
import br.edu.infnet.modelo.Especialidade;
import br.edu.infnet.repositorio.MedicoRepositorio;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MedicoServico {

    private MedicoRepositorio repositorio = new MedicoRepositorio();
    private EspecialidadeServico especialidadeServico;

    public MedicoServico(EspecialidadeServico especialidadeServico) {
        this.especialidadeServico = especialidadeServico;
    }

    // Cadastro de medico
    public synchronized Medico cadastrar(String nome, String email, String senha, String telefone, String crm, List<Integer> especialidadeIds) {

        String[] campos = {nome, email, senha, telefone, crm};

        for (String campo : campos) {
            if (campo == null || campo.isBlank()) {
                throw new IllegalArgumentException("Todos os campos sao obrigatorios.");
            }

            if (campo.contains(";") || campo.contains("\n") || campo.contains("\r")) {
                throw new IllegalArgumentException("Caracteres invalidos.");
            }
        }

        email = email.trim();
        crm = crm.trim();

        if (especialidadeIds == null || especialidadeIds.isEmpty()) {
            throw new IllegalArgumentException("Informe pelo menos uma especialidade.");
        }

        // Verifica se o CRM ou email ja esta cadastrado
        for (Medico medico : repositorio.listar()) {
            if (medico.getCrm().equalsIgnoreCase(crm)) {
                throw new IllegalArgumentException("CRM ja cadastrado.");
            }

            if (medico.getEmail().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException("Email ja cadastrado.");
            }
        }

        Medico medico = new Medico(
                repositorio.proximoId(), nome, email,
                Senhas.gerar(senha), telefone, crm);

        // Vincula as especialidades ao medico
        for (Integer id : especialidadeIds) {
            Especialidade especialidade = especialidadeServico.buscarPorId(id);
            medico.adicionarEspecialidade(especialidade);
        }

        repositorio.adicionar(medico);

        return medico;
    }

    // Lista os medicos cadastrados
    public List<Medico> listar() {
        return repositorio.listar();
    }

    // Busca um medico pelo ID
    public Medico buscarPorId(int id) {
        Medico medico = repositorio.buscarPorId(id);

        if (medico == null) {
            throw new IllegalArgumentException("Medico nao encontrado.");
        }
        return medico;
    }
}