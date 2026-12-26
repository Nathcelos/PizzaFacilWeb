
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

/**
 * Representa um item pertencente a um pedido realizado na pizzaria.
 * <p>
 * Armazena informações sobre o produto selecionado, o possível segundo
 * sabor, o tamanho, a descrição do item, a quantidade, o preço unitário
 * e o subtotal correspondente.
 * </p>
 *
 * A entidade é mapeada para a tabela {@code pedido_itens}
 * do banco de dados.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(name = "pedido_itens")
public class PedidoItemEntity {

    /**
     * Identificador único do item do pedido.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Pedido ao qual o item está associado.
     * Representa um relacionamento muitos-para-um.
     * A associação é obrigatória.
     */
    @ManyToOne
    @JoinColumn(name = "pedido_id", nullable = false)
    private PedidoEntity pedido;

    /**
     * Produto principal selecionado para o item do pedido.
     * Representa um relacionamento muitos-para-um.
     * A associação é obrigatória.
     */
    @ManyToOne
    @JoinColumn(name = "produto_id", nullable = false)
    private ProdutoEntity produto;

    /**
     * Segundo sabor associado ao item do pedido, quando informado.
     * Representa um relacionamento muitos-para-um com a entidade ProdutoEntity.
     * A associação é opcional.
     */
    @ManyToOne
    @JoinColumn(name = "segundo_sabor_id")
    private ProdutoEntity segundoSabor;

    /**
     * Tamanho selecionado para o item do pedido.
     * Campo obrigatório, com limite de 20 caracteres.
     */
    @Column(nullable = false, length = 20)
    private String tamanho;

    /**
     * Descrição do item incluído no pedido.
     * Campo obrigatório, com limite de 200 caracteres.
     */
    @Column(name = "descricao_item", nullable = false, length = 200)
    private String descricaoItem;

    /**
     * Quantidade do item incluída no pedido.
     * Campo obrigatório.
     */
    @Column(nullable = false)
    private Integer quantidade;

    /**
     * Preço unitário do item no momento do pedido.
     * Campo obrigatório, armazenado com duas casas decimais.
     */
    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoUnitario;

    /**
     * Valor subtotal correspondente ao item do pedido.
     * Campo obrigatório, armazenado com duas casas decimais.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;
}