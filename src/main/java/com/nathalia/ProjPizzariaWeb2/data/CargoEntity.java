
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import lombok.Data;

/**
 * Representa um cargo cadastrado no sistema da pizzaria.
 * <p>
 * Armazena o nome do cargo, utilizado para identificar as funções
 * ou posições existentes no estabelecimento.
 * </p>
 *
 * A entidade é mapeada para a tabela {@code cargos} do banco de dados.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(name = "cargos")
public class CargoEntity {

    /**
     * Identificador único do cargo.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Nome do cargo.
     * Campo obrigatório, único e limitado a 30 caracteres.
     */
    @Column(nullable = false, unique = true, length = 30)
    private String nome;
}