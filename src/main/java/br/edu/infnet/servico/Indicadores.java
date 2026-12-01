package br.edu.infnet.servico;

import br.edu.infnet.modelo.Atendimento;
import br.edu.infnet.modelo.Consulta;
import java.util.List;
import java.math.BigDecimal;

public class Indicadores {

    // Calcula as horas trabalhadas pelo medico
    public double horasTrabalhadas(int medicoId, List<Atendimento> atendimentos) {
        int minutos = 0;

        for (Atendimento atendimento : atendimentos) {
            if (atendimento.getMedicoId() == medicoId) {
                minutos += atendimento.getDuracaoRealMin();
            }
        }

        return minutos / 60.0;
    }

    // Calcula o faturamento das consultas realizadas
    public BigDecimal totalFaturado(List<Consulta> consultas) {
        BigDecimal total = BigDecimal.ZERO;

        for (Consulta consulta : consultas) {
            if (consulta.getStatus().equals("REALIZADA")) {
                total = total.add(consulta.getValorCobrado());
            }
        }

        return total;
    }

    // Retorna a quantidade de atendimentos
    public int totalAtendido(List<Atendimento> atendimentos) {
        return atendimentos.size();
    }
}