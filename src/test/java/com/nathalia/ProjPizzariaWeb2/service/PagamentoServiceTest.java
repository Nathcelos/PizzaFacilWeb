
package com.nathalia.ProjPizzariaWeb2.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class PagamentoServiceTest {

    // Cria serviços simulados para os testes.
    private final PedidoService pedidos = mock(PedidoService.class);
    private final CaixaService caixa = mock(CaixaService.class);

    // Instancia o serviço de relatórios que será testado.
    private final RelatorioService service = new RelatorioService(pedidos, caixa);

    // No sistema web, a venda é considerada paga quando o pedido é "Concluído".
    // Cria um pedido de exemplo com data, valor e status informados.
    private PedidoService.Pedido pedido(String data, String valor, String status) {
        BigDecimal total = new BigDecimal(valor);
        return new PedidoService.Pedido(1, 1, "Cliente", "", data, total, total,
                BigDecimal.ZERO, "Balcão", "", "", "", "", "PIX", "", status,
                List.of());
    }

    // Simula os dados dos pedidos e do caixa e gera o relatório
    // para o período informado.
    private RelatorioService.Relatorio gerar(String inicio, String fim,
            PedidoService.Pedido... lista) {
        BigDecimal zero = BigDecimal.ZERO;

        // Configura os pedidos que serão retornados pelo serviço simulado.
        when(pedidos.listar()).thenReturn(List.of(lista));

        // Simula um caixa sem movimentações.
        when(caixa.consultar()).thenReturn(new CaixaService.Caixa(
                false, "-", zero, zero, zero, zero, List.of()));

        // Gera o relatório utilizando as datas recebidas.
        return service.gerar(LocalDate.parse(inicio), LocalDate.parse(fim));
    }


    // ========================================================
    // TESTES DE CÁLCULO DAS VENDAS
    // ========================================================

    // Verifica se somente os pedidos concluídos na data informada
    // são considerados no total de vendas.
    @Test
    void deveSomarSomentePagamentosPagosNoDia() {
        var relatorio = gerar("2026-12-14", "2026-12-14",
                pedido("2026-12-14", "50.00", "Concluído"),
                pedido("2026-12-14", "30.00", "Pendente"),
                pedido("2026-12-13", "20.00", "Concluído"));

        // Confirma que somente a venda concluída no dia foi contabilizada.
        assertEquals(new BigDecimal("50.00"), relatorio.totalVendas());

        // Exibe o valor esperado e o valor obtido no console.
        System.out.println("OK - Vendas do dia: esperado R$ 50,00 | obtido R$ "
                + String.format("%.2f", relatorio.totalVendas()));
    }

    // Verifica se o relatório soma somente os pedidos concluídos
    // dentro do período selecionado.
    @Test
    void deveSomarPagamentosPagosDentroDoPeriodo() {
        var relatorio = gerar("2026-12-10", "2026-12-12",
                pedido("2026-12-10", "30.00", "Concluído"),
                pedido("2026-12-12", "50.00", "Concluído"),
                pedido("2026-12-15", "20.00", "Concluído"));

        // Confirma que os pedidos fora do período não foram contabilizados.
        assertEquals(new BigDecimal("80.00"), relatorio.totalVendas());

        // Exibe o valor esperado e o valor obtido no console.
        System.out.println("OK - Vendas por período: esperado R$ 80,00 | obtido R$ "
                + String.format("%.2f", relatorio.totalVendas()));
    }

    // Verifica se o relatório retorna zero quando não existem
    // vendas no período selecionado.
    @Test
    void deveRetornarZeroQuandoNaoExistiremVendasNoPeriodo() {
        var relatorio = gerar("2026-12-10", "2026-12-14");

        // Confirma que o total de vendas é zero.
        assertEquals(BigDecimal.ZERO, relatorio.totalVendas());

        // Exibe o resultado no console.
        System.out.println("OK - Período sem vendas: esperado R$ 0,00 | obtido R$ "
                + String.format("%.2f", relatorio.totalVendas()));
    }
}