
package com.nathalia.ProjPizzariaWeb2.data;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório responsável pelo acesso e gerenciamento dos dados
 * dos cargos cadastrados no sistema.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações de
 * persistência, consulta, atualização e exclusão de cargos.
 * </p>
 *
 * @author Nathalia
 */
public interface CargoRepository extends JpaRepository<CargoEntity, Integer> {

    /**
     * Busca um cargo pelo seu nome.
     *
     * @param nome nome utilizado como critério de busca.
     * @return um {@link Optional} contendo o cargo encontrado,
     *         ou vazio caso nenhum cargo corresponda ao nome informado.
     */
    Optional<CargoEntity> findByNome(String nome);
}