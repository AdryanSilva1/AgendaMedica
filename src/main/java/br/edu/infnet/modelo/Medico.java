package br.edu.infnet.modelo;

import java.util.ArrayList;
import java.util.List;

public class Medico extends Usuario {

    private String crm;
    private List<Especialidade> especialidades;

    public Medico(int id, String nome, String email, String senha,
                  String telefone, String crm) {
        super(id, nome, email, senha, telefone);
        this.crm = crm;
        this.especialidades = new ArrayList<>();
    }

    public String getCrm() {
        return crm;
    }

    public List<Especialidade> getEspecialidades() {
        return especialidades;
    }

    public void adicionarEspecialidade(Especialidade especialidade) {
        especialidades.add(especialidade);
    }

    // Converte os dados do medico em uma linha do CSV
    @Override
    public String paraCsv() {
        String especialidadeIds = "";

        for (Especialidade especialidade : especialidades) {
            if (!especialidadeIds.isEmpty()) {
                especialidadeIds += "|";
            }

            especialidadeIds += especialidade.getId();
        }

        return getId() + ";" + getNome() + ";" + getEmail() + ";"
                + getSenha() + ";" + getTelefone() + ";" + crm + ";" + especialidadeIds;
    }

    // Cria um medico a partir de uma linha do CSV
    public static Medico deCsv(String linha) {
        String[] campos = linha.split(";", -1);

        Medico medico = new Medico(Integer.parseInt(campos[0]), campos[1],
                campos[2], campos[3], campos[4], campos[5]);

        if (!campos[6].isEmpty()) {
            String[] ids = campos[6].split("\\|");

            for (String id : ids) {
                Especialidade especialidade = new Especialidade(Integer.parseInt(id), "", "");
                medico.adicionarEspecialidade(especialidade);
            }
        }

        return medico;
    }
}