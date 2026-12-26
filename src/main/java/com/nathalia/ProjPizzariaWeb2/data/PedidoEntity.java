
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa um pedido realizado no sistema da pizzaria.
 * <p>
 * Armazena informações sobre o pedido, incluindo o cliente,
 * o funcionário responsável, a data de realização, o status,
 * os valores financeiros e as observações relacionadas ao pedido.
 * </p>
 *
 * A entidade é mapeada para a tabela {@code pedidos} do banco de dados.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(name = "pedidos")
public class PedidoEntity {

    /**
     * Identificador único do pedido.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Cliente responsável pelo pedido.
     * Representa um relacionamento muitos-para-um.
     * A associação é obrigatória.
     */
    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteEntity cliente;

    /**
     * Funcionário responsável pelo pedido.
     * Representa um relacionamento muitos-para-um.
     * A associação é obrigatória.
     */
    @ManyToOne
    @JoinColumn(name = "funcionario_id", nullable = false)
    private FuncionarioEntity funcionario;

    /**
     * Data e horário em que o pedido foi realizado.
     * Campo obrigatório, preenchido automaticamente antes da primeira persistência
     * caso não tenha sido informado.
     */
    @Column(name = "data_pedido", nullable = false)
    private LocalDateTime dataPedido;

    /**
     * Situação atual do pedido no sistema.
     * Campo obrigatório, com limite de 40 caracteres.
     */
    @Column(nullable = false, length = 40)
    private String status;

    /**
     * Valor subtotal do pedido, antes da aplicação da taxa de entrega.
     * Campo obrigatório, armazenado com duas casas decimais.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    /**
     * Valor da taxa de entrega associada ao pedido.
     * Campo obrigatório, armazenado com duas casas decimais.
     */
    @Column(name = "taxa_entrega", nullable = false, precision = 10, scale = 2)
    private BigDecimal taxaEntrega;

    /**
     * Valor total do pedido.
     * Campo obrigatório, armazenado com duas casas decimais.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    /**
     * Observações adicionais relacionadas ao pedido.
     * Campo opcional, com limite de 500 caracteres.
     */
    @Column(length = 500)
    private String observacoes;

    /**
     * Método executado automaticamente antes da primeira persistência
     * da entidade no banco de dados.
     * <p>
     * Define a data do pedido como o momento atual, caso não esteja preenchida.
     * Também inicializa o status com "Aguardando confirmação" e os valores
     * financeiros com zero quando seus respectivos atributos estiverem nulos.
     * </p>
     */
    @PrePersist
    protected void onCreate() {
        if (dataPedido == null) {
            dataPedido = LocalDateTime.now();
        }
        if (status == null) {
            status = "Aguardando confirmação";
        }
        if (subtotal == null) {
            subtotal = BigDecimal.ZERO;
        }
        if (taxaEntrega == null) {
            taxaEntrega = BigDecimal.ZERO;
        }
        if (total == null) {
            total = BigDecimal.ZERO;
        }
    }
}