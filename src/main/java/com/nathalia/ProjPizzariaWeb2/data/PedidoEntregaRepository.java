
package com.nathalia.ProjPizzariaWeb2.data;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório responsável pelo acesso e gerenciamento dos dados
 * das entregas associadas aos pedidos da pizzaria.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações de
 * persistência, consulta, atualização e exclusão dos registros de entrega.
 * </p>
 *
 * @author Nathalia
 */
public interface PedidoEntregaRepository
        extends JpaRepository<PedidoEntregaEntity, Integer> {

    /**
     * Busca o registro de entrega associado ao pedido informado.
     *
     * @param pedido pedido utilizado como critério de busca.
     * @return um {@link Optional} contendo o registro de entrega encontrado,
     *         ou vazio caso não exista uma entrega associada ao pedido informado.
     */
    Optional<PedidoEntregaEntity> findByPedido(PedidoEntity pedido);
}