
package com.nathalia.ProjPizzariaWeb2.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório responsável pelas operações de acesso a dados do histórico
 * de alterações de status dos pedidos.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações padrão de
 * persistência, consulta, atualização e exclusão de registros da entidade
 * {@link PedidoStatusHistoricoEntity}.
 * <p>
 * A anotação {@link Repository} identifica esta interface como um
 * componente de acesso a dados do Spring.
 *
 * @author Nathalia
 */
@Repository
public interface PedidoStatusHistoricoRepository extends JpaRepository<PedidoStatusHistoricoEntity, Integer> {

}