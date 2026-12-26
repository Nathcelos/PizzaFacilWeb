
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

/**
 * Entidade responsável por representar os preços dos produtos de acordo
 * com seus respectivos tamanhos.
 * <p>
 * Armazena o produto relacionado, o tamanho e o preço correspondente.
 * Os dados são persistidos na tabela {@code produto_precos}.
 * <p>
 * Possui uma restrição de unicidade que impede o cadastro de mais de um
 * preço para a mesma combinação de produto e tamanho.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(
    name = "produto_precos",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"produto_id", "tamanho"}
        )
    }
)
public class ProdutoPrecoEntity {

    /**
     * Identificador único do registro de preço.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Produto ao qual o preço está associado.
     * O relacionamento é obrigatório.
     */
    @ManyToOne
    @JoinColumn(name = "produto_id", nullable = false)
    private ProdutoEntity produto;

    /**
     * Tamanho do produto ao qual o preço corresponde.
     * Campo obrigatório, com tamanho máximo de 20 caracteres.
     */
    @Column(nullable = false, length = 20)
    private String tamanho;

    /**
     * Valor do produto para o tamanho informado.
     * Campo obrigatório, com precisão de até 10 dígitos,
     * sendo 2 casas decimais reservadas para a parte fracionária.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;
}