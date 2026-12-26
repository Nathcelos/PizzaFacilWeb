
package com.nathalia.ProjPizzariaWeb2.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório responsável pelas operações de acesso a dados dos produtos
 * cadastrados no sistema.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações padrão de
 * persistência, consulta, atualização e exclusão de registros da entidade
 * {@link ProdutoEntity}.
 * <p>
 * A anotação {@link Repository} identifica esta interface como um
 * componente de acesso a dados do Spring.
 *
 * @author Nathalia
 */
@Repository
public interface ProdutoRepository extends JpaRepository<ProdutoEntity, Integer> {

}