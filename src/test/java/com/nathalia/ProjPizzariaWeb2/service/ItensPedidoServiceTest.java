
package com.nathalia.ProjPizzariaWeb2.service;

// Importações para realizar as verificações e configurar os mocks.
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.nathalia.ProjPizzariaWeb2.data.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ItensPedidoServiceTest {

    // Repositórios simulados para isolar os testes do banco de dados.
    private final PedidoRepository pedidos = mock(PedidoRepository.class);
    private final ClienteRepository clientes = mock(ClienteRepository.class);
    private final FuncionarioRepository funcionarios = mock(FuncionarioRepository.class);
    private final ProdutoRepository produtos = mock(ProdutoRepository.class);
    private final ProdutoPrecoRepository precos = mock(ProdutoPrecoRepository.class);

    // Serviço utilizado nos testes, recebendo os repositórios simulados.
    private final PedidoService service = new PedidoService(pedidos,
            mock(PedidoItemRepository.class), mock(PedidoPagamentoRepository.class),
            mock(PedidoEntregaRepository.class),
            mock(PedidoStatusHistoricoRepository.class),
            clientes, funcionarios, produtos, precos);

    // Cria um pedido de teste contendo uma pizza com a quantidade informada.
    private PedidoService.NovoPedido pizzas(int quantidade) {
        var item = new PedidoService.Item("pizza", 1, null, "media", quantidade,
                null, null, null);

        return new PedidoService.NovoPedido(1, "Balcão", "", "", "", "",
                "PIX", "", List.of(item));
    }

    // Configura os dados simulados necessários para cadastrar um pedido.
    private void prepararCadastro() {

        // Produto utilizado no teste.
        ProdutoEntity produto = new ProdutoEntity();
        produto.setNome("Calabresa");
        produto.setCategoria("pizza");

        // Preço da pizza no tamanho médio.
        ProdutoPrecoEntity preco = new ProdutoPrecoEntity();
        preco.setTamanho("media");
        preco.setPreco(new BigDecimal("45.00"));

        // Simula a existência de cliente, funcionário e produto.
        when(clientes.findById(1)).thenReturn(Optional.of(new ClienteEntity()));
        when(funcionarios.findById(1)).thenReturn(Optional.of(new FuncionarioEntity()));
        when(produtos.findById(1)).thenReturn(Optional.of(produto));

        // Retorna o preço cadastrado para o produto.
        when(precos.findByProduto(produto)).thenReturn(List.of(preco));

        // Simula o salvamento do pedido e define sua data.
        when(pedidos.save(any())).thenAnswer(chamada -> {
            PedidoEntity salvo = chamada.getArgument(0);
            salvo.setDataPedido(LocalDateTime.now());
            return salvo;
        });
    }

    @Test
    void deveCalcularSubtotalAutomaticamenteAoCadastrar() {
        prepararCadastro();

        // Cadastra duas pizzas de R$ 45,00 cada.
        var salvo = service.salvar(null, pizzas(2), 1);

        // Verifica se o subtotal foi calculado corretamente.
        assertEquals(new BigDecimal("90.00"), salvo.subtotal());

        System.out.println("OK - Subtotal automático: esperado R$ 90,00 | obtido R$ "
                + String.format("%.2f", salvo.subtotal()));
    }

    @Test
    void deveRecalcularSubtotalAoAlterarQuantidade() {
        prepararCadastro();

        // Simula um pedido existente que ainda está pendente.
        PedidoEntity existente = new PedidoEntity();
        existente.setStatus("Pendente");
        existente.setDataPedido(LocalDateTime.now());

        when(pedidos.findById(1)).thenReturn(Optional.of(existente));

        // Atualiza o pedido para três pizzas de R$ 45,00 cada.
        var atualizado = service.salvar(1, pizzas(3), 1);

        // Verifica se o subtotal foi recalculado para R$ 135,00.
        assertEquals(new BigDecimal("135.00"), atualizado.subtotal());

        System.out.println("OK - Subtotal atualizado: esperado R$ 135,00 | obtido R$ "
                + String.format("%.2f", atualizado.subtotal()));
    }

    @Test
    void naoDeveCadastrarItemComQuantidadeZero() {
        prepararCadastro();

        // Verifica se o sistema rejeita um item com quantidade igual a zero.
        assertThrows(IllegalArgumentException.class,
                () -> service.salvar(null, pizzas(0), 1));

        System.out.println("OK - Validação: sistema rejeitou quantidade zero.");
    }
}