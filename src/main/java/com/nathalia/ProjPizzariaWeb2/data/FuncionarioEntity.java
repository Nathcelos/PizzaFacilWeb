
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Representa um funcionário cadastrado no sistema da pizzaria.
 * <p>
 * Armazena os dados pessoais, informações de contato, cargo,
 * usuário associado, situação cadastral e data de criação
 * do registro do funcionário.
 * </p>
 *
 * A entidade é mapeada para a tabela {@code funcionarios}
 * do banco de dados.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(name = "funcionarios")
public class FuncionarioEntity {

    /**
     * Identificador único do funcionário.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Usuário associado ao funcionário.
     * Representa um relacionamento um-para-um.
     * A associação é obrigatória e possui restrição de unicidade.
     */
    @OneToOne
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private UsuarioEntity usuario;

    /**
     * Cargo atribuído ao funcionário.
     * Representa um relacionamento muitos-para-um.
     * A associação é obrigatória.
     */
    @ManyToOne
    @JoinColumn(name = "cargo_id", nullable = false)
    private CargoEntity cargo;

    /**
     * Nome completo do funcionário.
     * Campo obrigatório, com limite de 120 caracteres.
     */
    @Column(nullable = false, length = 120)
    private String nome;

    /**
     * Cadastro de Pessoa Física (CPF) do funcionário.
     * Campo obrigatório, único e limitado a 14 caracteres.
     */
    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    /**
     * Número de telefone para contato com o funcionário.
     * Campo obrigatório, com limite de 20 caracteres.
     */
    @Column(nullable = false, length = 20)
    private String telefone;

    /**
     * Endereço de e-mail do funcionário.
     * Campo obrigatório, com limite de 120 caracteres.
     */
    @Column(nullable = false, length = 120)
    private String email;

    /**
     * Situação atual do funcionário no sistema.
     * Campo obrigatório, com limite de 10 caracteres.
     */
    @Column(nullable = false, length = 10)
    private String status;

    /**
     * Data e horário de criação do cadastro do funcionário.
     * Campo obrigatório, preenchido automaticamente antes da primeira persistência.
     */
    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    /**
     * Método executado automaticamente antes da primeira persistência
     * da entidade no banco de dados.
     * <p>
     * Define a data e o horário de criação do cadastro como o momento
     * atual, caso o atributo {@code criadoEm} ainda não esteja preenchido.
     * </p>
     */
    @PrePersist
    public void prePersist() {
        if (criadoEm == null) {
            criadoEm = LocalDateTime.now();
        }
    }
}