
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa uma sessão de caixa no sistema da pizzaria.
 * <p>
 * Armazena informações sobre a abertura e o fechamento do caixa,
 * incluindo o funcionário responsável, os valores iniciais,
 * as entradas, as saídas e o saldo final.
 * </p>
 *
 * A entidade é mapeada para a tabela {@code caixa_sessoes} do banco de dados.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(name = "caixa_sessoes")
public class CaixaSessaoEntity {

    /**
     * Identificador único da sessão de caixa.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Funcionário associado à sessão de caixa.
     * Representa um relacionamento muitos-para-um.
     */
    @ManyToOne
    @JoinColumn(name = "funcionario_id")
    private FuncionarioEntity funcionario;

    /**
     * Nome ou identificação do responsável pela sessão de caixa.
     * Campo obrigatório, com limite de 120 caracteres.
     */
    @Column(nullable = false, length = 120)
    private String responsavel;

    /**
     * Valor disponível no caixa no momento da abertura da sessão.
     * Campo obrigatório, armazenado com duas casas decimais.
     */
    @Column(name = "valor_inicial", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorInicial;

    /**
     * Valor total das entradas registradas durante a sessão.
     * Campo obrigatório, armazenado com duas casas decimais.
     */
    @Column(name = "total_entradas", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalEntradas;

    /**
     * Valor total das saídas registradas durante a sessão.
     * Campo obrigatório, armazenado com duas casas decimais.
     */
    @Column(name = "total_saidas", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalSaidas;

    /**
     * Saldo final calculado para a sessão de caixa.
     * Armazenado com duas casas decimais.
     */
    @Column(name = "saldo_final", precision = 10, scale = 2)
    private BigDecimal saldoFinal;

    /**
     * Data e horário em que a sessão de caixa foi aberta.
     * Campo obrigatório.
     */
    @Column(name = "aberto_em", nullable = false)
    private LocalDateTime abertoEm;

    /**
     * Data e horário em que a sessão de caixa foi fechada.
     * Pode permanecer nulo enquanto a sessão não for encerrada.
     */
    @Column(name = "fechado_em")
    private LocalDateTime fechadoEm;

    /**
     * Situação atual da sessão de caixa.
     * Campo obrigatório, com limite de 10 caracteres.
     */
    @Column(nullable = false, length = 10)
    private String status;

    /**
     * Método executado automaticamente antes da primeira persistência
     * da entidade no banco de dados.
     * <p>
     * Inicializa com zero os valores financeiros que não tenham sido
     * informados e define a data e o horário de abertura como o momento
     * atual, caso esses dados ainda não estejam preenchidos.
     * </p>
     */
    @PrePersist
    protected void onCreate() {
        if (valorInicial == null) {
            valorInicial = BigDecimal.ZERO;
        }
        if (totalEntradas == null) {
            totalEntradas = BigDecimal.ZERO;
        }
        if (totalSaidas == null) {
            totalSaidas = BigDecimal.ZERO;
        }
        if (abertoEm == null) {
            abertoEm = LocalDateTime.now();
        }
    }
}