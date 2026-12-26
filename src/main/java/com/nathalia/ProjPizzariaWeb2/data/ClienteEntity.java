
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Representa um cliente cadastrado no sistema da pizzaria.
 * <p>
 * Armazena os dados pessoais e de contato do cliente, suas informações
 * de endereço e as datas de criação e atualização do cadastro.
 * </p>
 *
 * A entidade é mapeada para a tabela {@code clientes} do banco de dados.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(name = "clientes")
public class ClienteEntity {

    /**
     * Identificador único do cliente.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Nome completo do cliente.
     * Campo obrigatório, com limite de 120 caracteres.
     */
    @Column(nullable = false, length = 120)
    private String nome;

    /**
     * Cadastro de Pessoa Física (CPF) do cliente.
     * Campo obrigatório, único e limitado a 14 caracteres.
     */
    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    /**
     * Número de telefone para contato com o cliente.
     * Campo obrigatório, com limite de 20 caracteres.
     */
    @Column(nullable = false, length = 20)
    private String telefone;

    /**
     * Endereço de e-mail do cliente.
     * Campo opcional, com limite de 120 caracteres.
     */
    @Column(length = 120)
    private String email;

    /**
     * Código de Endereçamento Postal (CEP) do endereço do cliente.
     * Campo opcional, com limite de 9 caracteres.
     */
    @Column(length = 9)
    private String cep;

    /**
     * Nome da rua ou logradouro do endereço do cliente.
     * Campo opcional, com limite de 150 caracteres.
     */
    @Column(length = 150)
    private String rua;

    /**
     * Número do imóvel no endereço do cliente.
     * Campo opcional, com limite de 20 caracteres.
     */
    @Column(length = 20)
    private String numero;

    /**
     * Bairro correspondente ao endereço do cliente.
     * Campo opcional, com limite de 100 caracteres.
     */
    @Column(length = 100)
    private String bairro;

    /**
     * Informações adicionais sobre o endereço do cliente.
     * Campo opcional, com limite de 150 caracteres.
     */
    @Column(length = 150)
    private String complemento;

    /**
     * Data e horário de criação do cadastro do cliente.
     * Campo obrigatório, preenchido automaticamente antes da primeira persistência.
     */
    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    /**
     * Data e horário da última atualização do cadastro do cliente.
     * Atualizado automaticamente antes de cada alteração persistida.
     */
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /**
     * Método executado automaticamente antes da primeira persistência
     * da entidade no banco de dados.
     * <p>
     * Define as datas de criação e atualização com o momento atual,
     * caso esses atributos ainda não estejam preenchidos.
     * </p>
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