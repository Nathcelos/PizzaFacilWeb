
package com.nathalia.ProjPizzariaWeb2.data;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório responsável pelas operações de acesso a dados dos usuários
 * cadastrados no sistema.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações padrão de
 * persistência, consulta, atualização e exclusão de registros da entidade
 * {@link UsuarioEntity}.
 *
 * @author Nathalia
 */
public interface UsuarioRepository extends JpaRepository<UsuarioEntity, Integer> {

    /**
     * Busca um usuário pelo seu nome de login.
     *
     * @param login nome de login utilizado como critério de busca
     * @return um {@link Optional} contendo o usuário encontrado,
     *         ou vazio caso não exista usuário com o login informado
     */
    Optional<UsuarioEntity> findByLogin(String login);
}