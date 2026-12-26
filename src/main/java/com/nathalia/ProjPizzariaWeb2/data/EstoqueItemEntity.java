
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Representa um item cadastrado no estoque da pizzaria.
 * <p>
 * Armazena informações sobre os produtos e insumos utilizados pelo
 * estabelecimento, incluindo nome, categoria, quantidade disponível,
 * unidade de medida, estoque mínimo, fornecedor e validade.
 * Também registra as datas de criação e atualização do cadastro.
 * </p>
 *
 * A entidade é mapeada para a tabela {@code estoque_itens}
 * do banco de dados.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(name = "estoque_itens")
public class EstoqueItemEntity {

    /**
     * Identificador único do item de estoque.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Nome do item cadastrado no estoque.
     * Campo obrigatório, com limite de 120 caracteres.
     */
    @Column(nullable = false, length = 120)
    private String nome;

    /**
     * Categoria à qual o item pertence.
     * Campo obrigatório, com limite de 20 caracteres.
     */
    @Column(nullable = false, length = 20)
    private String categoria;

    /**
     * Quantidade atualmente disponível do item no estoque.
     * Campo obrigatório, armazenado com duas casas decimais.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal quantidade;

    /**
     * Unidade de medida utilizada para controlar a quantidade do item.
     * Campo obrigatório, com limite de 20 caracteres.
     */
    @Column(nullable = false, length = 20)
    private String unidade;

    /**
     * Quantidade mínima estabelecida para o item no estoque.
     * Campo obrigatório, armazenado com duas casas decimais.
     */
    @Column(name = "estoque_minimo", nullable = false, precision = 10, scale = 2)
    private BigDecimal estoqueMinimo;

    /**
     * Nome do fornecedor responsável pelo fornecimento do item.
     * Campo opcional, com limite de 120 caracteres.
     */
    @Column(length = 120)
    private String fornecedor;

    /**
     * Data de validade do item.
     * Campo opcional.
     */
    private LocalDate validade;

    /**
     * Data e horário de criação do cadastro do item.
     * Campo obrigatório, preenchido automaticamente antes da primeira persistência.
     */
    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    /**
     * Data e horário da última atualização do cadastro do item.
     * Atualizado automaticamente antes de cada alteração persistida.
     */
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /**
     * Método executado automaticamente antes da primeira persistência
     * da entidade no banco de dados.
     * <p>
     * Inicializa a quantidade e o estoque mínimo com zero quando
     * esses valores não estiverem preenchidos. Também define as datas
     * de criação e atualização com o momento atual, caso estejam nulas.
     * </p>
     */
    @PrePersist
    protected void onCreate() {
        if (quantidade == null) {
            quantidade = BigDecimal.ZERO;
        }
        if (estoqueMinimo == null) {
            estoqueMinimo = BigDecimal.ZERO;
        }
        if (criadoEm == null) {
            criadoEm = LocalDateTime.now();
        }
        if (atualizadoEm == null) {
            atualizadoEm = LocalDateTime.now();
        }
    }

    /**
     * Método executado automaticamente antes de uma atualização
     * da entidade no banco de dados.
     * <p>
     * Atualiza o atributo {@code atualizadoEm} com a data e o horário
     * atuais.
     * </p>
     */
    @PreUpdate
    protected void onUpdate() {
        atualizadoEm = LocalDateTime.now();
    }
}