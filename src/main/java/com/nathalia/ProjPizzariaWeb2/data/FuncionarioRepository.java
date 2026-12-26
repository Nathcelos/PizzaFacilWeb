
package com.nathalia.ProjPizzariaWeb2.data;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório responsável pelo acesso e gerenciamento dos dados
 * dos funcionários cadastrados no sistema da pizzaria.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações de
 * persistência, consulta, atualização e exclusão de funcionários.
 * </p>
 *
 * @author Nathalia
 */
public interface FuncionarioRepository extends JpaRepository<FuncionarioEntity, Integer> {

    /**
     * Busca um funcionário associado ao usuário informado.
     *
     * @param usuario usuário utilizado como critério de busca.
     * @return um {@link Optional} contendo o funcionário encontrado,
     *         ou vazio caso nenhum funcionário esteja associado ao usuário informado.
     */
    Optional<FuncionarioEntity> findByUsuario(UsuarioEntity usuario);
}