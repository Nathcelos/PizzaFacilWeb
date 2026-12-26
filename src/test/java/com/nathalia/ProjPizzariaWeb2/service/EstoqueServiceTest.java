
package com.nathalia.ProjPizzariaWeb2.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import com.nathalia.ProjPizzariaWeb2.data.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class EstoqueServiceTest {

    // Cria o serviço com repositórios simulados (mocks),
    // sem precisar acessar o banco de dados.
    private final EstoqueService service = new EstoqueService(
            mock(EstoqueItemRepository.class),
            mock(EstoqueMovimentacaoRepository.class),
            mock(FuncionarioRepository.class));

    // Verifica se o sistema rejeita uma quantidade negativa no estoque.
    @Test
    void quantidadeNegativaERecusada() {
        EstoqueItemEntity item = new EstoqueItemEntity();
        item.setNome("Farinha");
        item.setQuantidade(new BigDecimal("-1"));
        item.setEstoqueMinimo(BigDecimal.ONE);

        assertThrows(IllegalArgumentException.class, () -> service.salvar(null, item));

        // Exibe a confirmação do teste no console.
        System.out.println("OK - Estoque: o sistema rejeitou quantidade negativa.");
    }

    // Verifica se o sistema impede o cadastro de um item sem nome.
    @Test
    void itemSemNomeERecusado() {
        assertThrows(IllegalArgumentException.class,
                () -> service.salvar(null, new EstoqueItemEntity()));

        // Exibe a confirmação do teste no console.
        System.out.println("OK - Estoque: o sistema rejeitou um item sem nome.");
    }
}