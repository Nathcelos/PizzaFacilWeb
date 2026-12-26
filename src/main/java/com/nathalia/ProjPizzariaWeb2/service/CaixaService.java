
package com.nathalia.ProjPizzariaWeb2.service;

import com.nathalia.ProjPizzariaWeb2.data.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço responsável por gerenciar as operações e regras de negócio
 * relacionadas ao caixa da pizzaria.
 * <p>
 * Controla a abertura e o fechamento do caixa, consulta o saldo e as
 * movimentações financeiras, registra entradas e saídas e integra
 * automaticamente as vendas de pedidos concluídos às movimentações do caixa.
 *
 * @author Nathalia
 */
@Service
public class CaixaService {

    /** Repositório responsável pelas operações das sessões de caixa. */
    private final CaixaSessaoRepository sessoes;

    /** Repositório responsável pelas operações das movimentações do caixa. */
    private final CaixaMovimentacaoRepository movimentacoes;

    /** Repositório responsável pelas consultas dos pedidos. */
    private final PedidoRepository pedidos;

    /** Repositório responsável pelas consultas dos pagamentos dos pedidos. */
    private final PedidoPagamentoRepository pagamentos;

    /**
     * Inicializa o serviço com os repositórios necessários para gerenciar
     * as sessões, movimentações, pedidos e pagamentos.
     *
     * @param sessoes repositório de sessões de caixa
     * @param movimentacoes repositório de movimentações financeiras
     * @param pedidos repositório de pedidos
     * @param pagamentos repositório de pagamentos dos pedidos
     */
    public CaixaService(CaixaSessaoRepository sessoes,
            CaixaMovimentacaoRepository movimentacoes,
            PedidoRepository pedidos, PedidoPagamentoRepository pagamentos) {
        this.sessoes = sessoes;
        this.movimentacoes = movimentacoes;
        this.pedidos = pedidos;
        this.pagamentos = pagamentos;
    }

    /**
     * Representa uma movimentação financeira do caixa para apresentação
     * das informações ao usuário.
     *
     * @param data data da movimentação
     * @param descricao descrição da movimentação
     * @param tipo tipo da movimentação, entrada ou saída
     * @param pagamento forma de pagamento utilizada
     * @param valor valor financeiro da movimentação
     */
    public record Movimento(String data, String descricao, String tipo,
            String pagamento, BigDecimal valor) {}

    /**
     * Representa o resumo das informações financeiras do caixa.
     *
     * @param aberto indica se existe uma sessão de caixa aberta
     * @param responsavel nome do responsável pela sessão
     * @param valorInicial valor inicial informado na abertura do caixa
     * @param totalEntradas soma das movimentações de entrada
     * @param totalSaidas soma das movimentações de saída
     * @param saldo saldo atual calculado do caixa
     * @param movimentacoes lista de movimentações financeiras registradas
     */
    public record Caixa(boolean aberto, String responsavel, BigDecimal valorInicial,
            BigDecimal totalEntradas, BigDecimal totalSaidas, BigDecimal saldo,
            List<Movimento> movimentacoes) {}

    /**
     * Consulta a situação atual do caixa e suas movimentações financeiras.
     * <p>
     * Caso exista uma sessão aberta, registra as vendas de pedidos concluídos
     * que ainda não possuem movimentação associada.
     * <p>
     * Calcula o total de entradas, saídas e o saldo atual. Caso não exista
     * sessão aberta, retorna um resumo indicando o caixa fechado, com valores
     * financeiros zerados.
     *
     * @return objeto {@link Caixa} contendo a situação, os valores e as
     *         movimentações do caixa
     */
    @Transactional
    public Caixa consultar() {
        CaixaSessaoEntity sessao = sessoes.findFirstByStatus("aberto").orElse(null);

        if (sessao != null) {
            registrarVendas(sessao);
        }

        List<Movimento> lista = movimentacoes.findAll().stream().map(m -> new Movimento(
                m.getDataMovimentacao().toLocalDate().toString(), m.getDescricao(),
                m.getTipo(), m.getFormaPagamento(), m.getValor())).toList();

        BigDecimal zero = BigDecimal.ZERO;
        if (sessao == null) {
            return new Caixa(false, "-", zero, zero, zero, zero, lista);
        }

        BigDecimal entradas = total(sessao, "entrada");
        BigDecimal saidas = total(sessao, "saida");

        return new Caixa(true, sessao.getResponsavel(), sessao.getValorInicial(),
                entradas, saidas,
                sessao.getValorInicial().add(entradas).subtract(saidas), lista);
    }

    /**
     * Abre uma nova sessão de caixa com o responsável e o valor inicial
     * informados.
     * <p>
     * Impede a abertura de uma nova sessão quando já existe um caixa aberto.
     * Também valida o preenchimento do responsável e a existência de um
     * valor inicial não negativo.
     *
     * @param responsavel nome do responsável pelo caixa
     * @param valorInicial valor disponível no momento da abertura
     * @throws IllegalArgumentException se já existir um caixa aberto ou se
     *         os dados informados forem inválidos
     */
    public void abrir(String responsavel, BigDecimal valorInicial) {
        if (sessoes.findFirstByStatus("aberto").isPresent()) {
            throw new IllegalArgumentException("O caixa já está aberto.");
        }
        if (responsavel == null || responsavel.isBlank()
                || valorInicial == null || valorInicial.signum() < 0) {
            throw new IllegalArgumentException("Informe o responsável e o valor inicial.");
        }
        CaixaSessaoEntity sessao = new CaixaSessaoEntity();
        sessao.setResponsavel(responsavel);
        sessao.setValorInicial(valorInicial);
        sessao.setStatus("aberto");
        sessoes.save(sessao);
    }

    /**
     * Registra uma movimentação manual de entrada ou saída no caixa aberto.
     * <p>
     * Valida o tipo da movimentação, a descrição e o valor informado antes
     * de salvar o registro.
     *
     * @param tipo tipo da movimentação, aceitando {@code entrada} ou {@code saida}
     * @param descricao descrição da movimentação
     * @param pagamento forma de pagamento utilizada
     * @param valor valor da movimentação, obrigatoriamente maior que zero
     * @throws IllegalArgumentException se o tipo ou os dados da movimentação
     *         forem inválidos ou se não existir uma sessão de caixa aberta
     */
    public void movimentar(String tipo, String descricao, String pagamento,
            BigDecimal valor) {
        if (!"entrada".equals(tipo) && !"saida".equals(tipo)) {
            throw new IllegalArgumentException("Tipo de movimentação inválido.");
        }
        if (descricao == null || descricao.isBlank()
                || valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Informe descrição e valor maior que zero.");
        }
        salvar(sessaoAberta(), null, tipo, descricao, pagamento, valor);
    }

    /**
     * Fecha a sessão de caixa atualmente aberta.
     * <p>
     * Antes do fechamento, registra as vendas de pedidos concluídos que ainda
     * não possuem movimentação associada. Em seguida, calcula os totais de
     * entradas e saídas, determina o saldo final, registra a data e hora
     * do fechamento e altera o status da sessão para {@code fechado}.
     *
     * @throws IllegalArgumentException se não existir uma sessão de caixa aberta
     */
    @Transactional
    public void fechar() {
        CaixaSessaoEntity sessao = sessaoAberta();
        registrarVendas(sessao);

        sessao.setTotalEntradas(total(sessao, "entrada"));
        sessao.setTotalSaidas(total(sessao, "saida"));
        sessao.setSaldoFinal(sessao.getValorInicial()
                .add(sessao.getTotalEntradas()).subtract(sessao.getTotalSaidas()));
        sessao.setFechadoEm(LocalDateTime.now());
        sessao.setStatus("fechado");
        sessoes.save(sessao);
    }

    /**
     * Recupera a sessão de caixa que possui status {@code aberto}.
     *
     * @return sessão de caixa atualmente aberta
     * @throws IllegalArgumentException se não existir uma sessão aberta
     */
    private CaixaSessaoEntity sessaoAberta() {
        return sessoes.findFirstByStatus("aberto").orElseThrow(
                () -> new IllegalArgumentException("O caixa está fechado."));
    }

    /**
     * Registra automaticamente as vendas dos pedidos concluídos que ainda
     * não possuem movimentação financeira associada.
     * <p>
     * Considera apenas pedidos com total maior que zero e utiliza a forma
     * de pagamento cadastrada. Caso não exista uma forma de pagamento
     * registrada, utiliza a descrição {@code Não informado}.
     *
     * @param sessao sessão de caixa à qual as movimentações serão associadas
     */
    private void registrarVendas(CaixaSessaoEntity sessao) {
        for (PedidoEntity pedido : pedidos.findByStatus("Concluído")) {
            if (pedido.getTotal().signum() > 0 && !movimentacoes.existsByPedido(pedido)) {
                String forma = pagamentos.findByPedido(pedido)
                        .map(PedidoPagamentoEntity::getFormaPagamento)
                        .orElse("Não informado");
                salvar(sessao, pedido, "entrada",
                        "Venda do pedido #" + pedido.getId(), forma, pedido.getTotal());
            }
        }
    }

    /**
     * Cria e persiste uma movimentação financeira vinculada à sessão de caixa.
     * <p>
     * Quando informada, a movimentação também é associada a um pedido.
     *
     * @param sessao sessão de caixa relacionada à movimentação
     * @param pedido pedido associado à movimentação, podendo ser nulo
     * @param tipo tipo da movimentação, entrada ou saída
     * @param descricao descrição da movimentação
     * @param pagamento forma de pagamento utilizada
     * @param valor valor financeiro da movimentação
     */
    private void salvar(CaixaSessaoEntity sessao, PedidoEntity pedido, String tipo,
            String descricao, String pagamento, BigDecimal valor) {
        CaixaMovimentacaoEntity mov = new CaixaMovimentacaoEntity();
        mov.setSessao(sessao);
        mov.setPedido(pedido);
        mov.setTipo(tipo);
        mov.setDescricao(descricao);
        mov.setFormaPagamento(pagamento);
        mov.setValor(valor);
        movimentacoes.save(mov);
    }

    /**
     * Calcula o valor total das movimentações de um determinado tipo
     * pertencentes a uma sessão de caixa.
     * <p>
     * Soma os valores das movimentações cujo tipo corresponde ao informado.
     *
     * @param sessao sessão de caixa utilizada na consulta
     * @param tipo tipo de movimentação considerado no cálculo
     * @return soma dos valores das movimentações encontradas, ou
     *         {@link BigDecimal#ZERO} caso não existam movimentações
     *         correspondentes
     */
    private BigDecimal total(CaixaSessaoEntity sessao, String tipo) {
        return movimentacoes.findBySessao(sessao).stream()
                .filter(m -> m.getTipo().equals(tipo))
                .map(CaixaMovimentacaoEntity::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}