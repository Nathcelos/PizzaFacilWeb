
package com.nathalia.ProjPizzariaWeb2.data;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório responsável pelo acesso e gerenciamento dos dados
 * das movimentações de estoque da pizzaria.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações de
 * persistência, consulta, atualização e exclusão de movimentações.
 * </p>
 *
 * @author Nathalia
 */
public interface EstoqueMovimentacaoRepository
        extends JpaRepository<EstoqueMovimentacaoEntity, Integer> {

    /**
     * Busca todas as movimentações associadas ao item de estoque informado.
     *
     * @param estoqueItem item utilizado como critério de busca.
     * @return lista de movimentações relacionadas ao item informado.
     */
    List<EstoqueMovimentacaoEntity> findByEstoqueItem(EstoqueItemEntity estoqueItem);
}