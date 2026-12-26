
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa uma movimentação realizada no estoque da pizzaria.
 * <p>
 * Armazena informações sobre as alterações na quantidade dos itens
 * em estoque, incluindo o item movimentado, o funcionário associado,
 * o tipo de movimentação, a quantidade, a descrição e a data do registro.
 * </p>
 *
 * A entidade é mapeada para a tabela {@code estoque_movimentacoes}
 * do banco de dados.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(name = "estoque_movimentacoes")
public class EstoqueMovimentacaoEntity {

    /**
     * Identificador único da movimentação de estoque.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Item de estoque relacionado à movimentação.
     * Representa um relacionamento muitos-para-um.
     * A associação é obrigatória.
     */
    @ManyToOne
    @JoinColumn(name = "estoque_item_id", nullable = false)
    private EstoqueItemEntity estoqueItem;

    /**
     * Funcionário associado à movimentação de estoque.
     * Representa um relacionamento muitos-para-um.
     * A associação pode permanecer nula.
     */
    @ManyToOne
    @JoinColumn(name = "funcionario_id")
    private FuncionarioEntity funcionario;

    /**
     * Tipo da movimentação realizada no estoque.
     * Campo obrigatório, com limite de 20 caracteres.
     */
    @Column(nullable = false, length = 20)
    private String tipo;

    /**
     * Quantidade movimentada do item de estoque.
     * Campo obrigatório, armazenado com duas casas decimais.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal quantidade;

    /**
     * Descrição ou observação referente à movimentação.
     * Campo opcional, com limite de 200 caracteres.
     */
    @Column(length = 200)
    private String descricao;

    /**
     * Data e horário em que a movimentação foi registrada.
     * Campo obrigatório, preenchido automaticamente antes da primeira persistência.
     */
    @Column(name = "movimentado_em", nullable = false)
    private LocalDateTime movimentadoEm;

    /**
     * Método executado automaticamente antes da primeira persistência
     * da entidade no banco de dados.
     * <p>
     * Define a data e o horário da movimentação como o momento atual,
     * caso o atributo {@code movimentadoEm} ainda não esteja preenchido.
     * </p>
     */
    @PrePersist
    protected void onCreate() {
        if (movimentadoEm == null) {
            movimentadoEm = LocalDateTime.now();
        }
    }
}