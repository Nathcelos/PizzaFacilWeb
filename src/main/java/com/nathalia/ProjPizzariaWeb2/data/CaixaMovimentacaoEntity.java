
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade responsável por representar as movimentações financeiras
 * realizadas no caixa da pizzaria.
 *
 * <p>Armazena informações sobre a sessão do caixa, o pedido relacionado,
 * o funcionário responsável, a data da movimentação, sua descrição,
 * tipo, forma de pagamento e valor.</p>
 *
 * <p>Os dados desta entidade são persistidos na tabela
 * caixa_movimentacoes do banco de dados.</p>
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(name = "caixa_movimentacoes")
public class CaixaMovimentacaoEntity {

    /** Identificador único da movimentação financeira. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Sessão do caixa à qual a movimentação está vinculada.
     * Cada movimentação pertence obrigatoriamente a uma sessão do caixa.
     */
    @ManyToOne
    @JoinColumn(name = "sessao_id", nullable = false)
    private CaixaSessaoEntity sessao;

    /**
     * Pedido relacionado à movimentação financeira.
     * O relacionamento permite associar um pedido a uma única movimentação.
     */
    @OneToOne
    @JoinColumn(name = "pedido_id", unique = true)
    private PedidoEntity pedido;

    /**
     * Funcionário associado à movimentação financeira.
     * Permite identificar o funcionário relacionado ao registro.
     */
    @ManyToOne
    @JoinColumn(name = "funcionario_id")
    private FuncionarioEntity funcionario;

    /** Data e horário em que a movimentação financeira foi realizada. */
    @Column(name = "data_movimentacao", nullable = false)
    private LocalDateTime dataMovimentacao;

    /** Descrição da movimentação financeira, limitada a 200 caracteres. */
    @Column(nullable = false, length = 200)
    private String descricao;

    /** Tipo da movimentação financeira, como entrada ou saída. */
    @Column(nullable = false, length = 10)
    private String tipo;

    /** Forma de pagamento utilizada na movimentação financeira. */
    @Column(name = "forma_pagamento", nullable = false, length = 40)
    private String formaPagamento;

    /** Valor monetário correspondente à movimentação financeira. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    /**
     * Define automaticamente a data e o horário da movimentação
     * antes de sua primeira persistência no banco de dados.
     *
     * <p>A data é preenchida somente quando o atributo
     * dataMovimentacao ainda não possui um valor.</p>
     */
    @PrePersist
    protected void onCreate() {
        if (dataMovimentacao == null) {
            dataMovimentacao = LocalDateTime.now();
        }
    }
}
