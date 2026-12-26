
package com.nathalia.ProjPizzariaWeb2.service;

import com.nathalia.ProjPizzariaWeb2.data.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço responsável por gerenciar as operações e regras de negócio
 * relacionadas aos produtos da pizzaria.
 * <p>
 * Realiza o cadastro, a atualização, a listagem e a exclusão de produtos.
 * Também gerencia os preços associados aos produtos, considerando os
 * diferentes tamanhos disponíveis para pizzas e o preço único dos demais itens.
 *
 * @author Nathalia
 */
@Service
public class ProdutoService {

    /** Repositório responsável pelas operações dos produtos. */
    private final ProdutoRepository produtos;

    /** Repositório responsável pelas operações dos preços dos produtos. */
    private final ProdutoPrecoRepository precos;

    /**
     * Inicializa o serviço com os repositórios necessários para gerenciar
     * produtos e seus respectivos preços.
     *
     * @param produtos repositório de produtos
     * @param precos repositório de preços dos produtos
     */
    public ProdutoService(ProdutoRepository produtos, ProdutoPrecoRepository precos) {
        this.produtos = produtos;
        this.precos = precos;
    }

    /**
     * Representa os dados de um produto utilizados nas operações
     * e na apresentação das informações do sistema.
     *
     * @param codigo identificador do produto
     * @param nome nome do produto
     * @param categoria categoria à qual o produto pertence
     * @param descricao descrição do produto
     * @param disponibilidade situação de disponibilidade do produto
     * @param precoPequena preço da pizza no tamanho pequeno
     * @param precoMedia preço da pizza no tamanho médio
     * @param precoGrande preço da pizza no tamanho grande
     * @param precoProduto preço único dos produtos que não são pizzas
     */
    public record Produto(Integer codigo, String nome, String categoria,
            String descricao, String disponibilidade,
            BigDecimal precoPequena, BigDecimal precoMedia,
            BigDecimal precoGrande, BigDecimal precoProduto) {}

    /**
     * Lista todos os produtos cadastrados no sistema.
     * <p>
     * Converte cada entidade encontrada para o formato {@link Produto},
     * incluindo os preços associados a cada produto.
     *
     * @return lista de produtos convertidos;
     *         retorna uma lista vazia caso não existam registros
     */
    public List<Produto> listar() {
        return produtos.findAll().stream().map(this::converter).toList();
    }

    /**
     * Cadastra um novo produto ou atualiza os dados de um produto existente.
     * <p>
     * Valida o preenchimento do nome, salva as informações do produto
     * e registra seus preços conforme a categoria informada.
     * <p>
     * Para produtos da categoria "pizza", mantém os preços dos tamanhos
     * pequeno, médio e grande, removendo eventuais preços de modalidade única.
     * Para as demais categorias, mantém apenas o preço único, removendo
     * eventuais preços específicos de tamanhos de pizza.
     * <p>
     * Todas as operações são executadas dentro de uma única transação.
     *
     * @param id identificador do produto que será atualizado;
     *           nulo para cadastrar um novo produto
     * @param dados informações do produto que será salvo
     * @return dados do produto após a persistência, convertidos para {@link Produto}
     * @throws IllegalArgumentException se o nome não for informado
     *         ou se algum preço obrigatório for nulo ou menor ou igual a zero
     */
    @Transactional
    public Produto salvar(Integer id, Produto dados) {
        if (dados.nome() == null || dados.nome().isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }

        ProdutoEntity produto = id == null ? new ProdutoEntity() : buscar(id);
        produto.setNome(dados.nome().trim());
        produto.setCategoria(dados.categoria());
        produto.setDescricao(dados.descricao());
        produto.setDisponibilidade(dados.disponibilidade());
        produtos.save(produto);

        List<ProdutoPrecoEntity> lista = precos.findByProduto(produto);

        if ("pizza".equals(dados.categoria())) {
            lista.stream()
                    .filter(p -> "unico".equals(p.getTamanho()))
                    .forEach(precos::delete);

            salvarPreco(produto, "pequena", dados.precoPequena());
            salvarPreco(produto, "media", dados.precoMedia());
            salvarPreco(produto, "grande", dados.precoGrande());
        } else {
            lista.stream()
                    .filter(p -> !"unico".equals(p.getTamanho()))
                    .forEach(precos::delete);

            salvarPreco(produto, "unico", dados.precoProduto());
        }

        return converter(produto);
    }

    /**
     * Exclui um produto e todos os seus registros de preço associados.
     * <p>
     * Primeiro busca o produto pelo identificador, remove seus preços
     * cadastrados e, em seguida, exclui o próprio produto.
     * Todas as operações são executadas dentro de uma única transação.
     *
     * @param id identificador do produto que será excluído
     * @throws IllegalArgumentException se o produto não for encontrado
     */
    @Transactional
    public void excluir(Integer id) {
        ProdutoEntity produto = buscar(id);
        precos.deleteAll(precos.findByProduto(produto));
        produtos.delete(produto);
    }

    /**
     * Busca um produto pelo seu identificador.
     *
     * @param id identificador do produto procurado
     * @return entidade do produto encontrado
     * @throws IllegalArgumentException se o produto não for encontrado
     */
    private ProdutoEntity buscar(Integer id) {
        return produtos.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Produto não encontrado."));
    }

    /**
     * Cadastra ou atualiza o preço de um produto para um tamanho específico.
     * <p>
     * Valida se o valor informado é maior que zero. Em seguida, procura
     * um preço já cadastrado para o produto e tamanho correspondentes.
     * Se encontrar, atualiza o registro; caso contrário, cria um novo.
     *
     * @param produto produto ao qual o preço será associado
     * @param tamanho identificação do tamanho ou modalidade de preço
     * @param valor valor do preço que será salvo
     * @throws IllegalArgumentException se o valor for nulo, igual a zero
     *         ou negativo
     */
    private void salvarPreco(ProdutoEntity produto, String tamanho, BigDecimal valor) {
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Informe um preço maior que zero.");
        }

        ProdutoPrecoEntity preco = precos.findByProduto(produto).stream()
                .filter(p -> p.getTamanho().equals(tamanho))
                .findFirst()
                .orElseGet(ProdutoPrecoEntity::new);

        preco.setProduto(produto);
        preco.setTamanho(tamanho);
        preco.setPreco(valor);
        precos.save(preco);
    }

    /**
     * Converte uma entidade de produto para o record {@link Produto}.
     * <p>
     * Recupera os preços associados ao produto e identifica os valores
     * correspondentes a cada tamanho de pizza ou ao preço único.
     *
     * @param p entidade do produto que será convertida
     * @return representação dos dados do produto no formato {@link Produto}
     */
    private Produto converter(ProdutoEntity p) {
        List<ProdutoPrecoEntity> lista = precos.findByProduto(p);

        return new Produto(p.getId(), p.getNome(), p.getCategoria(),
                p.getDescricao(), p.getDisponibilidade(),
                valor(lista, "pequena"), valor(lista, "media"),
                valor(lista, "grande"), valor(lista, "unico"));
    }

    /**
     * Localiza o preço correspondente a um tamanho específico na lista
     * de preços de um produto.
     *
     * @param lista lista de preços cadastrados para o produto
     * @param tamanho identificação do tamanho ou modalidade de preço procurada
     * @return preço correspondente ao tamanho informado;
     *         {@code null} caso não exista um preço cadastrado para ele
     */
    private BigDecimal valor(List<ProdutoPrecoEntity> lista, String tamanho) {
        return lista.stream()
                .filter(p -> p.getTamanho().equals(tamanho))
                .map(ProdutoPrecoEntity::getPreco)
                .findFirst()
                .orElse(null);
    }
}