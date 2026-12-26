
package com.nathalia.ProjPizzariaWeb2.data;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório responsável pelas operações de acesso a dados dos pagamentos
 * dos pedidos.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações padrão de
 * persistência, consulta, atualização e exclusão de registros da entidade
 * {@link PedidoPagamentoEntity}.
 *
 * @author Nathalia
 */
public interface PedidoPagamentoRepository
        extends JpaRepository<PedidoPagamentoEntity, Integer> {

    /**
     * Busca o pagamento associado a um pedido específico.
     *
     * @param pedido pedido utilizado como critério de busca
     * @return um {@link Optional} contendo o pagamento encontrado,
     *         ou vazio caso não exista pagamento associado ao pedido
     */
    Optional<PedidoPagamentoEntity> findByPedido(PedidoEntity pedido);
}