package br.edu.infnet.servico;

import br.edu.infnet.modelo.Especialidade;
import br.edu.infnet.repositorio.EspecialidadeRepositorio;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EspecialidadeServicoTest {

    @Mock
    private EspecialidadeRepositorio repositorio;

    @InjectMocks
    private EspecialidadeServico servico;

    // Testa o cadastro de uma especialidade
    @Test
    void testarCadastro() {
        when(repositorio.listar()).thenReturn(List.of());
        when(repositorio.proximoId()).thenReturn(1);

        Especialidade especialidade = servico.cadastrar(
                "Cardiologia", "Cuidados do coracao");

        assertEquals(1, especialidade.getId());
        assertEquals("Cardiologia", especialidade.getNome());

        verify(repositorio).adicionar(especialidade);
    }

    // Testa o cadastro de uma especialidade duplicada
    @Test
    void testarCadastroDuplicado() {
        Especialidade especialidade = new Especialidade(
                1, "Cardiologia", "Cuidados do coracao");

        when(repositorio.listar()).thenReturn(
                List.of(especialidade));

        assertThrows(IllegalArgumentException.class, () -> {
            servico.cadastrar("Cardiologia", "Teste");
        });
    }

    // Testa o cadastro sem nome
    @Test
    void testarNomeVazio() {
        assertThrows(IllegalArgumentException.class, () -> {
            servico.cadastrar("", "Teste");
        });
    }

    // Testa a alteracao do valor da consulta
    @Test
    void testarAlteracaoPreco() {
        Especialidade especialidade = new Especialidade(
                1, "Cardiologia", "Cuidados do coracao");

        when(repositorio.buscarPorId(1))
                .thenReturn(especialidade);

        Especialidade resultado = servico.alterarPreco(
                1, new BigDecimal("150"), true);

        assertEquals(new BigDecimal("150"),
                resultado.getValorConsulta());

        assertTrue(resultado.isPrecoAtivo());

        verify(repositorio).atualizar(resultado);
    }

    // Testa a tentativa de cadastrar um preco negativo
    @Test
    void testarPrecoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> {
            servico.alterarPreco(
                    1, new BigDecimal("-50"), true);
        });
    }

    // Testa a busca de uma especialidade inexistente
    @Test
    void testarEspecialidadeInexistente() {
        when(repositorio.buscarPorId(99)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> {
            servico.buscarPorId(99);
        });
    }
}
