
package com.nathalia.ProjPizzariaWeb2.data;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório responsável pelo acesso e gerenciamento dos dados
 * das sessões de caixa no banco de dados.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações de
 * persistência, consulta, atualização e exclusão de sessões de caixa.
 * </p>
 *
 * @author Nathalia
 */
public interface CaixaSessaoRepository extends JpaRepository<CaixaSessaoEntity, Integer> {

    /**
     * Busca a primeira sessão de caixa encontrada com o status informado.
     *
     * @param status situação utilizada como critério de busca.
     * @return um {@link Optional} contendo a sessão encontrada,
     *         ou vazio caso nenhuma sessão corresponda ao status informado.
     */
    Optional<CaixaSessaoEntity> findFirstByStatus(String status);
}

