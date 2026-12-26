
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Representa as informações de entrega associadas a um pedido da pizzaria.
 * <p>
 * Armazena o tipo de entrega, os dados do endereço de destino,
 * o funcionário responsável pela entrega e o status da entrega.
 * </p>
 *
 * A entidade é mapeada para a tabela {@code pedido_entregas}
 * do banco de dados.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(name = "pedido_entregas")
public class PedidoEntregaEntity {

    /**
     * Identificador único do registro de entrega.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Pedido ao qual as informações de entrega estão associadas.
     * Representa um relacionamento um-para-um.
     * A associação é obrigatória e possui restrição de unicidade.
     */
    @OneToOne
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    private PedidoEntity pedido;

    /**
     * Tipo de entrega associado ao pedido.
     * Campo obrigatório, com limite de 20 caracteres.
     */
    @Column(nullable = false, length = 20)
    private String tipo;

    /**
     * Nome da rua ou logradouro do endereço de entrega.
     * Campo opcional, com limite de 150 caracteres.
     */
    @Column(length = 150)
    private String endereco;

    /**
     * Número do imóvel no endereço de entrega.
     * Campo opcional, com limite de 20 caracteres.
     */
    @Column(length = 20)
    private String numero;

    /**
     * Bairro correspondente ao endereço de entrega.
     * Campo opcional, com limite de 100 caracteres.
     */
    @Column(length = 100)
    private String bairro;

    /**
     * Informações adicionais sobre o endereço de entrega.
     * Campo opcional, com limite de 150 caracteres.
     */
    @Column(length = 150)
    private String complemento;

    /**
     * Funcionário associado à realização da entrega.
     * Representa um relacionamento muitos-para-um.
     * A associação pode permanecer nula.
     */
    @ManyToOne
    @JoinColumn(name = "entregador_id")
    private FuncionarioEntity entregador;

    /**
     * Situação atual da entrega do pedido.
     * Campo opcional, com limite de 40 caracteres.
     */
    @Column(name = "status_entrega", length = 40)
    private String statusEntrega;
}