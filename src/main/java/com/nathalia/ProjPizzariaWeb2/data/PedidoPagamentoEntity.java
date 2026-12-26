
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa o pagamento associado a um pedido realizado na pizzaria.
 * <p>
 * Armazena informações sobre a forma de pagamento utilizada,
 * o valor pago, a situação do pagamento e a data em que ele foi realizado.
 * </p>
 *
 * A entidade é mapeada para a tabela {@code pedido_pagamentos}
 * do banco de dados.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(name = "pedido_pagamentos")
public class PedidoPagamentoEntity {

    /**
     * Identificador único do registro de pagamento.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Pedido ao qual o pagamento está associado.
     * Representa um relacionamento um-para-um.
     * A associação é obrigatória e possui restrição de unicidade.
     */
    @OneToOne
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    private PedidoEntity pedido;

    /**
     * Forma de pagamento utilizada no pedido.
     * Campo obrigatório, com limite de 40 caracteres.
     */
    @Column(name = "forma_pagamento", nullable = false, length = 40)
    private String formaPagamento;

    /**
     * Valor correspondente ao pagamento do pedido.
     * Campo obrigatório, armazenado com duas casas decimais.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    /**
     * Situação atual do pagamento.
     * Campo obrigatório, com limite de 20 caracteres.
     */
    @Column(nullable = false, length = 20)
    private String status;

    /**
     * Data e horário em que o pagamento foi realizado.
     * Campo opcional, podendo permanecer nulo.
     */
    @Column(name = "pago_em")
    private LocalDateTime pagoEm;
}