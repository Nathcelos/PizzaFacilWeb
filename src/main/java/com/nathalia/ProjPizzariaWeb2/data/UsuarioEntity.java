
package com.nathalia.ProjPizzariaWeb2.data;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.PrePersist;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Entidade responsável por representar os usuários cadastrados no sistema.
 * <p>
 * Armazena informações de autenticação e controle de acesso, como login,
 * hash da senha, situação da conta e data de criação.
 * Os dados são persistidos na tabela {@code usuarios}.
 *
 * @author Nathalia
 */
@Data
@Entity
@Table(name = "usuarios")
public class UsuarioEntity {

    /**
     * Identificador único do usuário.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Nome de login utilizado pelo usuário para acessar o sistema.
     * Campo obrigatório, único e com tamanho máximo de 50 caracteres.
     */
    @Column(nullable = false, unique = true, length = 50)
    private String login;

    /**
     * Hash da senha do usuário, armazenado para fins de autenticação.
     * Campo obrigatório, com tamanho máximo de 255 caracteres.
     */
    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    /**
     * Indica se a conta do usuário está ativa.
     * Campo obrigatório, utilizado para controlar a situação de acesso.
     */
    @Column(nullable = false)
    private Boolean ativo;

    /**
     * Data e hora em que o usuário foi cadastrado.
     * Campo obrigatório, preenchido automaticamente antes da primeira
     * persistência caso ainda não tenha sido informado.
     */
    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    /**
     * Define a data e hora de criação do usuário antes de sua primeira
     * persistência.
     * <p>
     * Caso {@code criadoEm} esteja nulo, recebe a data e hora atuais
     * utilizando {@link LocalDateTime#now()}.
     */
    @PrePersist
    public void prePersist() {
        if (criadoEm == null) {
            criadoEm = LocalDateTime.now();
        }
    }
}