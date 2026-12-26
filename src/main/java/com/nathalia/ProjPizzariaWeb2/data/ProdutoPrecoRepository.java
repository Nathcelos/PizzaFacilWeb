
package com.nathalia.ProjPizzariaWeb2.data;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório responsável pelas operações de acesso a dados dos preços
 * dos produtos.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações padrão de
 * persistência, consulta, atualização e exclusão de registros da entidade
 * {@link ProdutoPrecoEntity}.
 *
 * @author Nathalia
 */
public interface ProdutoPrecoRepository extends JpaRepository<ProdutoPrecoEntity, Integer> {

    /**
     * Busca todos os registros de preços associados a um produto específico.
     *
     * @param produto produto utilizado como critério de busca
     * @return lista contendo os preços cadastrados para o produto informado;
     *         retorna uma lista vazia caso nenhum registro seja encontrado
     */
    List<ProdutoPrecoEntity> findByProduto(ProdutoEntity produto);
}