
package com.nathalia.ProjPizzariaWeb2.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.nathalia.ProjPizzariaWeb2.data.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PedidoServiceTest {

    // ========================================================
    // TESTES DE CONTAGEM DE PEDIDOS NOS RELATÓRIOS
    // ========================================================

    // Cria um pedido de exemplo com data e status informados.
    private PedidoService.Pedido pedido(String data, String status) {
        BigDecimal valor = new BigDecimal("45.00");
        return new PedidoService.Pedido(1, 1, "Cliente", "", data, valor, valor,
                BigDecimal.ZERO, "Balcão", "", "", "", "", "PIX", "", status,
                List.of());
    }

    // Gera um relatório utilizando pedidos e caixa simulados.
    // Recebe o período e a lista de pedidos que serão considerados.
    private RelatorioService.Relatorio relatorio(String inicio, String fim,
            PedidoService.Pedido... lista) {
        PedidoService pedidos = mock(PedidoService.class);
        CaixaService caixa = mock(CaixaService.class);
        BigDecimal zero = BigDecimal.ZERO;

        // Configura os pedidos retornados pelo serviço simulado.
        when(pedidos.listar()).thenReturn(List.of(lista));

        // Simula um caixa sem movimentações.
        when(caixa.consultar()).thenReturn(new CaixaService.Caixa(
                false, "-", zero, zero, zero, zero, List.of()));

        // Cria o relatório com as datas informadas.
        return new RelatorioService(pedidos, caixa)
                .gerar(LocalDate.parse(inicio), LocalDate.parse(fim));
    }

    // Verifica se o relatório conta somente os pedidos
    // realizados na data selecionada.
    @Test
    void deveContarPedidosNaDataInformada() {
        int total = relatorio("2026-12-14", "2026-12-14",
                pedido("2026-12-14", "Concluído"),
                pedido("2026-12-14", "Concluído"),
                pedido("2026-12-13", "Concluído")).totalPedidos();

        assertEquals(2, total);

        // Exibe a quantidade esperada e a quantidade obtida.
        System.out.println("OK - Pedidos por data: esperado 2 | obtido " + total);
    }

    // Verifica se o relatório contabiliza corretamente
    // os pedidos cancelados dentro do período.
    @Test
    void deveContarPedidosPorStatus() {
        int total = relatorio("2026-12-13", "2026-12-14",
                pedido("2026-12-14", "Cancelado"),
                pedido("2026-12-14", "Pendente"),
                pedido("2026-12-13", "Cancelado")).cancelados();

        assertEquals(2, total);

        // Exibe a quantidade esperada e a quantidade obtida.
        System.out.println("OK - Pedidos por status: esperado 2 | obtido " + total);
    }

    // Verifica se o relatório conta os pedidos concluídos
    // dentro do período, ignorando os que estão fora dele.
    @Test
    void deveContarPedidosEntreguesDentroDoPeriodo() {
        int total = relatorio("2026-12-10", "2026-12-12",
                pedido("2026-12-10", "Concluído"),
                pedido("2026-12-12", "Concluído"),
                pedido("2026-12-15", "Concluído"),
                pedido("2026-12-11", "Pendente")).totalPedidos();

        assertEquals(2, total);

        // Exibe a quantidade esperada e a quantidade obtida.
        System.out.println("OK - Pedidos concluídos no período: esperado 2 | obtido " + total);
    }

    // Verifica se o sistema rejeita períodos com datas invertidas.
    @Test
    void naoDeveAceitarPeriodoComDatasInvertidas() {
        assertThrows(IllegalArgumentException.class,
                () -> relatorio("2026-12-14", "2026-12-10"));

        // Exibe a confirmação da validação no console.
        System.out.println("OK - Validação de período: sistema rejeitou datas invertidas.");
    }


    // ========================================================
    // TESTES DAS REGRAS DE CADASTRO E GERENCIAMENTO DE PEDIDOS
    // ========================================================

    // Cria um repositório simulado para os testes de pedidos.
    private final PedidoRepository pedidos = mock(PedidoRepository.class);

    // Instancia o serviço utilizando repositórios simulados.
    private final PedidoService service = new PedidoService(pedidos,
            mock(PedidoItemRepository.class), mock(PedidoPagamentoRepository.class),
            mock(PedidoEntregaRepository.class),
            mock(PedidoStatusHistoricoRepository.class),
            mock(ClienteRepository.class), mock(FuncionarioRepository.class),
            mock(ProdutoRepository.class), mock(ProdutoPrecoRepository.class));

    // Verifica se uma busca por um identificador inexistente
    // gera uma exceção.
    @Test
    void naoDeveBuscarPedidoComIdInvalido() {
        // Simula que o pedido não foi encontrado no repositório.
        when(pedidos.findById(999)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.buscarPorNumero(999));

        // Exibe a confirmação do teste no console.
        System.out.println("OK - Busca de pedido: sistema rejeitou identificador inválido.");
    }

    // Verifica se o sistema impede o cadastro de pedidos sem produtos.
    @Test
    void pedidoSemItensERecusado() {
        var semItens = new PedidoService.NovoPedido(1, "Balcão", "", "",
                "", "", "PIX", "", List.of());

        assertThrows(IllegalArgumentException.class,
                () -> service.salvar(null, semItens, 1));

        // Exibe a confirmação do teste no console.
        System.out.println("OK - Validação: sistema rejeitou pedido sem produtos.");
    }

    // Verifica se um pedido concluído não pode ter seu status alterado.
    @Test
    void pedidoConcluidoNaoMudaDeStatus() {
        PedidoEntity concluido = new PedidoEntity();
        concluido.setStatus("Concluído");

        // Simula a busca de um pedido concluído.
        when(pedidos.findById(1)).thenReturn(Optional.of(concluido));

        assertThrows(IllegalArgumentException.class,
                () -> service.alterarStatus(1, "Em preparo", 1));

        // Exibe a confirmação do teste no console.
        System.out.println("OK - Regra de status: pedido concluído não pode ser alterado.");
    }
}