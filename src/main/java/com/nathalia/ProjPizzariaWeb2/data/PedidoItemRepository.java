
package com.nathalia.ProjPizzariaWeb2.data;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório responsável pelo acesso e gerenciamento dos dados
 * dos itens que compõem os pedidos da pizzaria.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações de
 * persistência, consulta, atualização e exclusão dos itens dos pedidos.
 * </p>
 *
 * @author Nathalia
 */
public interface PedidoItemRepository extends JpaRepository<PedidoItemEntity, Integer> {

    /**
     * Busca todos os itens associados ao pedido informado.
     *
     * @param pedido pedido utilizado como critério de busca.
     * @return lista contendo os itens relacionados ao pedido informado.
     */
    List<PedidoItemEntity> findByPedido(PedidoEntity pedido);
}