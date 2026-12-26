
package com.nathalia.ProjPizzariaWeb2.data;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório responsável pelas operações de acesso a dados dos pedidos.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações padrão de
 * persistência, consulta, atualização e exclusão de registros da entidade
 * {@link PedidoEntity}.
 *
 * @author Nathalia
 */
public interface PedidoRepository extends JpaRepository<PedidoEntity, Integer> {

    /**
     * Busca todos os pedidos que possuem o status informado.
     *
     * @param status status utilizado como critério de busca
     * @return lista de pedidos que correspondem ao status informado;
     *         retorna uma lista vazia caso nenhum pedido seja encontrado
     */
    List<PedidoEntity> findByStatus(String status);
}