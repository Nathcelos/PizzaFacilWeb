
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Entidade responsável por armazenar o histórico de alterações de status
 * dos pedidos.
 * <p>
 * Registra o pedido relacionado, o funcionário responsável pela alteração,
 * o status anterior, o novo status e a data em que a alteração ocorreu.
 * Os dados são armazenados na tabela {@code pedido_status_historico}.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(name = "pedido_status_historico")
public class PedidoStatusHistoricoEntity {

    /**
     * Identificador único do registro de histórico.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Pedido ao qual a alteração de status está relacionada.
     * O relacionamento é obrigatório.
     */
    @ManyToOne
    @JoinColumn(name = "pedido_id", nullable = false)
    private PedidoEntity pedido;

    /**
     * Funcionário responsável pela alteração do status.
     * O relacionamento é opcional.
     */
    @ManyToOne
    @JoinColumn(name = "funcionario_id")
    private FuncionarioEntity funcionario;

    /**
     * Status que o pedido possuía antes da alteração.
     * Campo opcional, com tamanho máximo de 40 caracteres.
     */
    @Column(name = "status_anterior", length = 40)
    private String statusAnterior;

    /**
     * Novo status atribuído ao pedido.
     * Campo obrigatório, com tamanho máximo de 40 caracteres.
     */
    @Column(name = "status_novo", nullable = false, length = 40)
    private String statusNovo;

    /**
     * Data e hora em que a alteração de status foi registrada.
     * Campo obrigatório, preenchido automaticamente caso não tenha sido informado.
     */
    @Column(name = "alterado_em", nullable = false)
    private LocalDateTime alteradoEm;

    /**
     * Define a data e hora do registro antes de sua primeira persistência.
     * <p>
     * Caso {@code alteradoEm} ainda não tenha sido informado, atribui
     * o momento atual utilizando {@link LocalDateTime#now()}.
     */
    @PrePersist
    protected void onCreate() {
        if (alteradoEm == null) {
            alteradoEm = LocalDateTime.now();
        }
    }
}