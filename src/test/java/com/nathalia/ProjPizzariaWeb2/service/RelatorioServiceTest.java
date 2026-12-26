
package com.nathalia.ProjPizzariaWeb2.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class RelatorioServiceTest {

    // Cria serviços simulados para evitar dependência de dados reais.
    private final PedidoService pedidos = mock(PedidoService.class);
    private final CaixaService caixa = mock(CaixaService.class);

    // Instancia o serviço de relatórios utilizando os mocks.
    private final RelatorioService service = new RelatorioService(pedidos, caixa);

    // Verifica se o relatório inclui um pedido concluído na data atual.
    @Test
    void deveGerarRelatorioComDataAtual() {
        LocalDate hoje = LocalDate.now();
        BigDecimal valor = new BigDecimal("45.00");
        BigDecimal zero = BigDecimal.ZERO;

        // Simula a consulta de pedidos, retornando um pedido concluído hoje.
        when(pedidos.listar()).thenReturn(List.of(new PedidoService.Pedido(
                1, 1, "Cliente", "", hoje.toString(), valor, valor, zero,
                "Balcão", "", "", "", "", "PIX", "", "Concluído", List.of())));

        // Simula a consulta do caixa sem movimentações.
        when(caixa.consultar()).thenReturn(new CaixaService.Caixa(
                false, "-", zero, zero, zero, zero, List.of()));

        // Gera o relatório considerando apenas a data atual.
        var relatorio = service.gerar(hoje, hoje);

        // Confirma que o relatório contabilizou um pedido.
        assertEquals(1, relatorio.totalPedidos());

        // Exibe a confirmação do teste no console.
        System.out.println("OK - Relatório do dia: incluiu o pedido concluído hoje.");
    }

    // Verifica se o sistema rejeita períodos com a data inicial
    // posterior à data final.
    @Test
    void periodoInvertidoERecusado() {
        assertThrows(IllegalArgumentException.class,
                () -> RelatorioService.validarPeriodo(
                        LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 10)));

        // Exibe a confirmação do teste no console.
        System.out.println("OK - Validação de período: sistema rejeitou datas invertidas.");
    }

    // Verifica se o sistema aceita um período com datas em ordem correta.
    @Test
    void periodoValidoEAceito() {
        assertDoesNotThrow(
                () -> RelatorioService.validarPeriodo(
                        LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 14)));

        // Exibe a confirmação do teste no console.
        System.out.println("OK - Validação de período: sistema aceitou datas corretas.");
    }
}