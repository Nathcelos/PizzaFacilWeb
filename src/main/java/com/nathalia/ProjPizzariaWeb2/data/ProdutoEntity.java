
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Entidade responsável por representar os produtos disponíveis no sistema
 * da pizzaria.
 * <p>
 * Armazena informações como nome, categoria, descrição, disponibilidade
 * e datas de criação e atualização do produto.
 * Os dados são persistidos na tabela {@code produtos}.
 * <p>
 * Possui uma restrição de unicidade que impede o cadastro de dois produtos
 * com a mesma combinação de categoria e nome.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(
    name = "produtos",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"categoria", "nome"}
        )
    }
)
public class ProdutoEntity {

    /**
     * Identificador único do produto.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Nome do produto.
     * Campo obrigatório, com tamanho máximo de 120 caracteres.
     */
    @Column(nullable = false, length = 120)
    private String nome;

    /**
     * Categoria à qual o produto pertence.
     * Campo obrigatório, com tamanho máximo de 20 caracteres.
     */
    @Column(nullable = false, length = 20)
    private String categoria;

    /**
     * Descrição detalhada do produto.
     * Utiliza o tipo TEXT no banco de dados e pode armazenar
     * textos mais extensos.
     */
    @Column(columnDefinition = "TEXT")
    private String descricao;

    /**
     * Situação de disponibilidade do produto.
     * Campo obrigatório, com tamanho máximo de 20 caracteres.
     */
    @Column(nullable = false, length = 20)
    private String disponibilidade;

    /**
     * Data e hora em que o produto foi criado.
     * Campo obrigatório, preenchido automaticamente antes da primeira
     * persistência caso ainda não tenha sido informado.
     */
    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    /**
     * Data e hora da última atualização do produto.
     * Atualizada automaticamente antes de cada operação de atualização.
     */
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /**
     * Define as datas de criação e atualização antes da primeira
     * persistência da entidade.
     * <p>
     * Caso {@code criadoEm} esteja nulo, recebe a data e hora atuais.
     * Caso {@code atualizadoEm} esteja nulo, também recebe a data e hora atuais.
     */
    @PrePersist
    protected void onCreate() {
        if (criadoEm == null) {
            criadoEm = LocalDateTime.now();
        }
        if (atualizadoEm == null) {
            atualizadoEm = LocalDateTime.now();
        }
    }

    /**
     * Atualiza a data e hora da última modificação antes da atualização
     * da entidade no banco de dados.
     */
    @PreUpdate
    protected void onUpdate() {
        atualizadoEm = LocalDateTime.now();
    }
}