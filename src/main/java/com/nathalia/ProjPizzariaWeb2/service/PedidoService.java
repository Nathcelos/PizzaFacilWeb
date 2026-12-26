
package com.nathalia.ProjPizzariaWeb2.service;

import com.nathalia.ProjPizzariaWeb2.data.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço responsável por gerenciar as operações e regras de negócio
 * relacionadas aos pedidos da pizzaria.
 * <p>
 * Realiza a criação, edição, consulta e alteração de status dos pedidos.
 * Também gerencia os itens, os dados de entrega, os pagamentos e o histórico
 * de alterações de status, além de calcular os valores e as taxas aplicáveis.
 *
 * @author Nathalia
 */
@Service
public class PedidoService {

    /** Valor fixo cobrado pela entrega dos pedidos na modalidade Delivery. */
    private static final BigDecimal TAXA_ENTREGA = new BigDecimal("7.00");

    /** Repositório responsável pelas operações dos pedidos. */
    private final PedidoRepository pedidos;

    /** Repositório responsável pelas operações dos itens dos pedidos. */
    private final PedidoItemRepository itens;

    /** Repositório responsável pelas operações dos pagamentos. */
    private final PedidoPagamentoRepository pagamentos;

    /** Repositório responsável pelos dados de entrega dos pedidos. */
    private final PedidoEntregaRepository entregas;

    /** Repositório responsável pelo histórico de alterações de status. */
    private final PedidoStatusHistoricoRepository historico;

    /** Repositório responsável pelas consultas dos clientes. */
    private final ClienteRepository clientes;

    /** Repositório responsável pelas consultas dos funcionários. */
    private final FuncionarioRepository funcionarios;

    /** Repositório responsável pelas consultas dos produtos. */
    private final ProdutoRepository produtos;

    /** Repositório responsável pela consulta dos preços dos produtos. */
    private final ProdutoPrecoRepository precos;

    /**
     * Inicializa o serviço com os repositórios necessários para gerenciar
     * pedidos, itens, pagamentos, entregas, histórico, clientes, funcionários,
     * produtos e preços.
     *
     * @param pedidos repositório de pedidos
     * @param itens repositório de itens dos pedidos
     * @param pagamentos repositório de pagamentos
     * @param entregas repositório de entregas
     * @param historico repositório do histórico de status
     * @param clientes repositório de clientes
     * @param funcionarios repositório de funcionários
     * @param produtos repositório de produtos
     * @param precos repositório de preços dos produtos
     */
    public PedidoService(PedidoRepository pedidos, PedidoItemRepository itens,
            PedidoPagamentoRepository pagamentos, PedidoEntregaRepository entregas,
            PedidoStatusHistoricoRepository historico, ClienteRepository clientes,
            FuncionarioRepository funcionarios, ProdutoRepository produtos,
            ProdutoPrecoRepository precos) {
        this.pedidos = pedidos;
        this.itens = itens;
        this.pagamentos = pagamentos;
        this.entregas = entregas;
        this.historico = historico;
        this.clientes = clientes;
        this.funcionarios = funcionarios;
        this.produtos = produtos;
        this.precos = precos;
    }

    /**
     * Representa um item que compõe um pedido, incluindo informações
     * do produto, sabores, tamanho, quantidade e valores.
     *
     * @param tipo categoria do produto
     * @param produtoId identificador do produto principal
     * @param segundoSaborId identificador do segundo sabor, quando informado
     * @param tamanho tamanho selecionado para o produto
     * @param quantidade quantidade solicitada
     * @param nome descrição do item
     * @param preco preço unitário do item
     * @param total subtotal do item
     */
    public record Item(String tipo, Integer produtoId, Integer segundoSaborId,
            String tamanho, Integer quantidade, String nome,
            BigDecimal preco, BigDecimal total) {}

    /**
     * Representa os dados necessários para cadastrar ou atualizar um pedido.
     *
     * @param clienteId identificador do cliente associado ao pedido
     * @param entrega modalidade de entrega selecionada
     * @param endereco endereço de entrega
     * @param numero número do endereço
     * @param bairro bairro do endereço
     * @param complemento complemento do endereço
     * @param pagamento forma de pagamento selecionada
     * @param observacoes observações adicionais sobre o pedido
     * @param itens lista de itens que compõem o pedido
     */
    public record NovoPedido(Integer clienteId, String entrega, String endereco,
            String numero, String bairro, String complemento,
            String pagamento, String observacoes, List<Item> itens) {}

    /**
     * Representa os dados completos de um pedido para consulta e apresentação.
     *
     * @param numero número identificador do pedido
     * @param clienteId identificador do cliente
     * @param cliente nome do cliente
     * @param telefone telefone de contato do cliente
     * @param data data do pedido no formato textual
     * @param valor valor total do pedido
     * @param subtotal valor dos itens antes da taxa de entrega
     * @param taxaEntrega valor cobrado pela entrega
     * @param entrega modalidade de entrega
     * @param endereco endereço de entrega
     * @param numeroEndereco número do endereço de entrega
     * @param bairro bairro de entrega
     * @param complemento complemento do endereço
     * @param pagamento forma de pagamento utilizada
     * @param observacoes observações do pedido
     * @param status situação atual do pedido
     * @param itens lista de itens que compõem o pedido
     */
    public record Pedido(Integer numero, Integer clienteId, String cliente,
            String telefone, String data, BigDecimal valor, BigDecimal subtotal,
            BigDecimal taxaEntrega, String entrega, String endereco,
            String numeroEndereco, String bairro, String complemento,
            String pagamento, String observacoes, String status, List<Item> itens) {}

    /**
     * Lista todos os pedidos cadastrados no sistema.
     * <p>
     * Converte cada entidade encontrada para o formato {@link Pedido},
     * utilizado na apresentação das informações.
     *
     * @return lista de pedidos convertidos;
     *         retorna uma lista vazia caso não existam registros
     */
    public List<Pedido> listar() {
        return pedidos.findAll().stream().map(this::converter).toList();
    }

    /**
     * Busca um pedido pelo seu identificador e retorna seus dados convertidos.
     *
     * @param id identificador do pedido procurado
     * @return dados do pedido no formato {@link Pedido}
     * @throws IllegalArgumentException se o pedido não for encontrado
     */
    public Pedido buscarPorNumero(Integer id) {
        return converter(buscar(id));
    }

    /**
     * Cadastra um novo pedido ou atualiza um pedido existente.
     * <p>
     * Valida a identificação do funcionário responsável, a presença de itens
     * e os dados obrigatórios de endereço quando a modalidade selecionada
     * for Delivery. Também verifica se o pedido ainda está aberto para edição.
     * <p>
     * Associa o pedido ao cliente e, no cadastro de um novo pedido,
     * ao funcionário responsável. Em seguida, substitui os itens anteriores
     * pelos itens informados, calcula o subtotal, a taxa de entrega e o valor
     * total, além de registrar os dados de entrega e pagamento.
     * <p>
     * Todas as operações são executadas dentro de uma única transação.
     *
     * @param id identificador do pedido que será atualizado;
     *           nulo para cadastrar um novo pedido
     * @param dados informações do pedido que será salvo
     * @param funcionarioId identificador do funcionário responsável pela operação
     * @return dados do pedido após a persistência, convertidos para {@link Pedido}
     * @throws IllegalArgumentException se a sessão do funcionário estiver
     *         ausente, se não houver itens, se faltarem dados obrigatórios
     *         de entrega, se o cliente não for encontrado ou se o pedido
     *         já estiver encerrado
     */
    @Transactional
    public Pedido salvar(Integer id, NovoPedido dados, Integer funcionarioId) {
        if (funcionarioId == null) {
            throw new IllegalArgumentException("Sessão expirada. Saia e entre novamente.");
        }
        if (dados.itens() == null || dados.itens().isEmpty()) {
            throw new IllegalArgumentException("Adicione pelo menos um produto.");
        }
        boolean delivery = "Delivery".equals(dados.entrega());
        if (delivery && (vazio(dados.endereco()) || vazio(dados.numero())
                || vazio(dados.bairro()))) {
            throw new IllegalArgumentException("Informe o endereço de entrega.");
        }

        PedidoEntity pedido = id == null ? new PedidoEntity() : buscar(id);
        verificarAberto(pedido);

        pedido.setCliente(clientes.findById(dados.clienteId()).orElseThrow(
                () -> new IllegalArgumentException("Cliente não encontrado.")));
        if (id == null) {
            pedido.setFuncionario(funcionarios.findById(funcionarioId).orElseThrow());
        }
        pedido.setObservacoes(dados.observacoes());
        pedidos.save(pedido);

        itens.deleteAll(itens.findByPedido(pedido));
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Item item : dados.itens()) {
            subtotal = subtotal.add(salvarItem(pedido, item));
        }

        BigDecimal taxa = delivery ? TAXA_ENTREGA : BigDecimal.ZERO;
        pedido.setSubtotal(subtotal);
        pedido.setTaxaEntrega(taxa);
        pedido.setTotal(subtotal.add(taxa));
        pedidos.save(pedido);

        PedidoEntregaEntity entrega = entregas.findByPedido(pedido)
                .orElseGet(PedidoEntregaEntity::new);
        entrega.setPedido(pedido);
        entrega.setTipo(dados.entrega());
        entrega.setEndereco(dados.endereco());
        entrega.setNumero(dados.numero());
        entrega.setBairro(dados.bairro());
        entrega.setComplemento(dados.complemento());
        entregas.save(entrega);

        PedidoPagamentoEntity pagamento = pagamentos.findByPedido(pedido)
                .orElseGet(PedidoPagamentoEntity::new);
        pagamento.setPedido(pedido);
        pagamento.setFormaPagamento(dados.pagamento());
        pagamento.setValor(pedido.getTotal());
        pagamento.setStatus("pendente");
        pagamentos.save(pagamento);

        return converter(pedido);
    }

    /**
     * Altera o status de um pedido e registra a mudança em seu histórico.
     * <p>
     * Verifica se o novo status foi informado e se o pedido ainda está aberto.
     * Registra o status anterior, o novo status e, quando disponível,
     * o funcionário responsável pela alteração.
     * <p>
     * Quando o novo status é "Concluído", atualiza o pagamento associado
     * para "pago" e registra a data e hora da quitação.
     * Todas as operações são executadas dentro de uma única transação.
     *
     * @param id identificador do pedido que terá o status alterado
     * @param status novo status do pedido
     * @param funcionarioId identificador do funcionário responsável pela alteração;
     *                      pode ser nulo
     * @throws IllegalArgumentException se o status não for informado
     *         ou se o pedido já estiver encerrado
     */
    @Transactional
    public void alterarStatus(Integer id, String status, Integer funcionarioId) {
        if (vazio(status)) {
            throw new IllegalArgumentException("O status é obrigatório.");
        }
        PedidoEntity pedido = buscar(id);
        verificarAberto(pedido);

        PedidoStatusHistoricoEntity registro = new PedidoStatusHistoricoEntity();
        registro.setPedido(pedido);
        registro.setStatusAnterior(pedido.getStatus());
        registro.setStatusNovo(status);
        if (funcionarioId != null) {
            registro.setFuncionario(funcionarios.findById(funcionarioId).orElse(null));
        }
        historico.save(registro);

        pedido.setStatus(status);
        pedidos.save(pedido);

        if ("Concluído".equals(status)) {
            pagamentos.findByPedido(pedido).ifPresent(p -> {
                p.setStatus("pago");
                p.setPagoEm(LocalDateTime.now());
                pagamentos.save(p);
            });
        }
    }

    /**
     * Valida e salva um item associado a um pedido.
     * <p>
     * Verifica se a quantidade é válida, recupera o produto e seu preço
     * de acordo com o tamanho selecionado. Quando existe um segundo sabor,
     * recupera também seu produto e utiliza o maior preço entre os dois.
     * <p>
     * Para produtos da categoria pizza, acrescenta o tamanho e a identificação
     * de pizza à descrição. Calcula o subtotal multiplicando o preço unitário
     * pela quantidade e persiste o item.
     *
     * @param pedido pedido ao qual o item será associado
     * @param item dados do item informado
     * @return subtotal calculado para o item
     * @throws IllegalArgumentException se a quantidade for nula ou menor
     *         ou igual a zero, se algum produto não for encontrado ou
     *         se não existir preço cadastrado para o tamanho informado
     */
    private BigDecimal salvarItem(PedidoEntity pedido, Item item) {
        if (item.quantidade() == null || item.quantidade() <= 0) {
            throw new IllegalArgumentException("Quantidade inválida.");
        }
        ProdutoEntity produto = produto(item.produtoId());
        BigDecimal preco = preco(produto, item.tamanho());
        String nome = produto.getNome();
        ProdutoEntity segundo = null;

        if (item.segundoSaborId() != null) {
            segundo = produto(item.segundoSaborId());
            preco = preco.max(preco(segundo, item.tamanho()));
            nome += " / " + segundo.getNome();
        }
        if ("pizza".equals(produto.getCategoria())) {
            nome = "Pizza " + item.tamanho() + ": " + nome;
        }

        PedidoItemEntity novo = new PedidoItemEntity();
        novo.setPedido(pedido);
        novo.setProduto(produto);
        novo.setSegundoSabor(segundo);
        novo.setTamanho(item.tamanho());
        novo.setDescricaoItem(nome);
        novo.setQuantidade(item.quantidade());
        novo.setPrecoUnitario(preco);
        novo.setSubtotal(preco.multiply(BigDecimal.valueOf(item.quantidade())));
        itens.save(novo);
        return novo.getSubtotal();
    }

    /**
     * Busca um produto pelo seu identificador.
     *
     * @param id identificador do produto procurado
     * @return entidade do produto encontrado
     * @throws IllegalArgumentException se o produto não for encontrado
     */
    private ProdutoEntity produto(Integer id) {
        return produtos.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Produto não encontrado."));
    }

    /**
     * Recupera o preço de um produto correspondente ao tamanho informado.
     * <p>
     * Consulta os preços cadastrados para o produto e seleciona aquele
     * cujo tamanho corresponde ao solicitado.
     *
     * @param produto produto cujo preço será consultado
     * @param tamanho tamanho utilizado para localizar o preço
     * @return preço correspondente ao produto e tamanho informados
     * @throws IllegalArgumentException se não existir preço cadastrado
     *         para o tamanho solicitado
     */
    private BigDecimal preco(ProdutoEntity produto, String tamanho) {
        return precos.findByProduto(produto).stream()
                .filter(p -> p.getTamanho().equals(tamanho))
                .map(ProdutoPrecoEntity::getPreco)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Produto sem preço: " + produto.getNome()));
    }

    /**
     * Busca um pedido pelo seu identificador.
     *
     * @param id identificador do pedido procurado
     * @return entidade do pedido encontrado
     * @throws IllegalArgumentException se o pedido não for encontrado
     */
    private PedidoEntity buscar(Integer id) {
        return pedidos.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Pedido não encontrado."));
    }

    /**
     * Verifica se um pedido ainda permite alterações.
     * <p>
     * Pedidos com status "Concluído" ou "Cancelado" são considerados
     * encerrados e não podem ser alterados pelas operações que utilizam
     * esta validação.
     *
     * @param pedido pedido cuja situação será verificada
     * @throws IllegalArgumentException se o pedido estiver concluído
     *         ou cancelado
     */
    private void verificarAberto(PedidoEntity pedido) {
        if ("Concluído".equals(pedido.getStatus())
                || "Cancelado".equals(pedido.getStatus())) {
            throw new IllegalArgumentException("Este pedido já foi encerrado.");
        }
    }

    /**
     * Verifica se um texto está vazio ou contém apenas espaços em branco.
     *
     * @param texto conteúdo que será verificado
     * @return {@code true} se o texto for nulo ou estiver em branco;
     *         {@code false} caso contrário
     */
    private boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }

    /**
     * Converte uma entidade de pedido para o record {@link Pedido}.
     * <p>
     * Recupera os dados de entrega e pagamento associados ao pedido,
     * além de converter seus itens para o formato {@link Item}.
     * Quando não existem dados de entrega ou pagamento cadastrados,
     * utiliza uma entidade de entrega vazia ou uma string vazia,
     * respectivamente.
     *
     * @param p entidade do pedido que será convertida
     * @return representação completa do pedido no formato {@link Pedido}
     */
    private Pedido converter(PedidoEntity p) {
        var entrega = entregas.findByPedido(p).orElseGet(PedidoEntregaEntity::new);
        String pagamento = pagamentos.findByPedido(p)
                .map(PedidoPagamentoEntity::getFormaPagamento).orElse("");

        List<Item> lista = itens.findByPedido(p).stream().map(i -> new Item(
                i.getProduto().getCategoria(), i.getProduto().getId(),
                i.getSegundoSabor() == null ? null : i.getSegundoSabor().getId(),
                i.getTamanho(), i.getQuantidade(), i.getDescricaoItem(),
                i.getPrecoUnitario(), i.getSubtotal())).toList();

        return new Pedido(p.getId(), p.getCliente().getId(), p.getCliente().getNome(),
                p.getCliente().getTelefone(), p.getDataPedido().toLocalDate().toString(),
                p.getTotal(), p.getSubtotal(), p.getTaxaEntrega(), entrega.getTipo(),
                entrega.getEndereco(), entrega.getNumero(), entrega.getBairro(),
                entrega.getComplemento(), pagamento, p.getObservacoes(),
                p.getStatus(), lista);
    }
}