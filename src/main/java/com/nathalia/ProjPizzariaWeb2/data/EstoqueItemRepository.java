
package com.nathalia.ProjPizzariaWeb2.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório responsável pelo acesso e gerenciamento dos dados
 * dos itens cadastrados no estoque da pizzaria.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações de
 * persistência, consulta, atualização e exclusão de itens do estoque,
 * utilizando o identificador do tipo Integer.
 * </p>
 *
 * A anotação {@link Repository} indica que a interface faz parte
 * da camada de persistência da aplicação.
 *
 * @author Nathalia
 */
@Repository
public interface EstoqueItemRepository extends JpaRepository<EstoqueItemEntity, Integer> {

}