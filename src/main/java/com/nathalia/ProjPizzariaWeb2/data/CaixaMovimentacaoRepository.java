
package com.nathalia.ProjPizzariaWeb2.data;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório responsável pelo acesso e gerenciamento dos dados das
 * movimentações financeiras do caixa.
 *
 * <p>Estende JpaRepository, disponibilizando operações de persistência,
 * consulta, atualização e exclusão de movimentações financeiras.</p>
 *
 * @author Nathalia
 */
public interface CaixaMovimentacaoRepository
        extends JpaRepository<CaixaMovimentacaoEntity, Integer> {

    /**
     * Busca todas as movimentações financeiras vinculadas a uma
     * determinada sessão do caixa.
     *
     * @param sessao sessão do caixa utilizada como critério de busca
     * @return lista de movimentações financeiras da sessão informada
     */
    List<CaixaMovimentacaoEntity> findBySessao(CaixaSessaoEntity sessao);

    /**
     * Verifica se existe alguma movimentação financeira associada
     * a um determinado pedido.
     *
     * @param pedido pedido utilizado como critério de verificação
     * @return true caso exista uma movimentação vinculada ao pedido;
     *         false caso contrário
     */
    boolean existsByPedido(PedidoEntity pedido);
}