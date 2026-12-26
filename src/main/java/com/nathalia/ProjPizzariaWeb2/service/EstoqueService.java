
package com.nathalia.ProjPizzariaWeb2.service;

import com.nathalia.ProjPizzariaWeb2.data.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço responsável por gerenciar as operações e regras de negócio
 * relacionadas ao controle de estoque da pizzaria.
 * <p>
 * Realiza a listagem, o cadastro, a atualização, os ajustes de quantidade
 * e a exclusão de itens do estoque. Também registra movimentações
 * correspondentes aos ajustes realizados.
 *
 * @author Nathalia
 */
@Service
public class EstoqueService {

    /** Repositório responsável pelas operações dos itens de estoque. */
    private final EstoqueItemRepository itens;

    /** Repositório responsável pelas operações das movimentações de estoque. */
    private final EstoqueMovimentacaoRepository movimentacoes;

    /** Repositório responsável pelas consultas dos funcionários. */
    private final FuncionarioRepository funcionarios;

    /**
     * Inicializa o serviço com os repositórios necessários para gerenciar
     * os itens, as movimentações e os funcionários.
     *
     * @param itens repositório de itens de estoque
     * @param movimentacoes repositório de movimentações de estoque
     * @param funcionarios repositório de funcionários
     */
    public EstoqueService(EstoqueItemRepository itens,
            EstoqueMovimentacaoRepository movimentacoes,
            FuncionarioRepository funcionarios) {
        this.itens = itens;
        this.movimentacoes = movimentacoes;
        this.funcionarios = funcionarios;
    }

    /**
     * Lista todos os itens cadastrados no estoque.
     *
     * @return lista contendo os itens encontrados;
     *         retorna uma lista vazia caso não existam registros
     */
    public List<EstoqueItemEntity> listar() {
        return itens.findAll();
    }

    /**
     * Cadastra um novo item ou atualiza um item existente no estoque.
     * <p>
     * Valida o nome e as quantidades informadas. Quando um identificador
     * é fornecido, recupera a data de criação do registro original
     * para preservá-la durante a atualização.
     *
     * @param id identificador do item que será atualizado; nulo para cadastro
     * @param item dados do item que será salvo
     * @return entidade do item após a persistência
     * @throws IllegalArgumentException se o nome estiver vazio,
     *         se alguma quantidade for nula ou negativa, ou se o item
     *         informado para atualização não for encontrado
     */
    public EstoqueItemEntity salvar(Integer id, EstoqueItemEntity item) {
        if (item.getNome() == null || item.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        validarQuantidade(item.getQuantidade());
        validarQuantidade(item.getEstoqueMinimo());

        item.setId(id);
        if (id != null) {
            item.setCriadoEm(buscar(id).getCriadoEm());
        }
        return itens.save(item);
    }

    /**
     * Ajusta a quantidade disponível de um item do estoque.
     * <p>
     * Atualiza a quantidade informada e, caso uma nova validade seja
     * fornecida, também atualiza esse campo. Quando existe diferença
     * entre a quantidade anterior e a nova, registra uma movimentação
     * do tipo {@code ajuste}.
     * <p>
     * Se um identificador de funcionário for informado, tenta associá-lo
     * à movimentação. Caso não encontre o funcionário, a associação
     * permanece nula.
     *
     * @param id identificador do item que terá seu estoque ajustado
     * @param quantidade nova quantidade do item
     * @param validade nova data de validade; pode ser nula
     * @param observacao descrição ou observação do ajuste
     * @param funcionarioId identificador do funcionário responsável;
     *                      pode ser nulo
     * @throws IllegalArgumentException se a quantidade for nula ou negativa
     *         ou se o item não for encontrado
     */
    @Transactional
    public void ajustar(Integer id, BigDecimal quantidade, LocalDate validade,
            String observacao, Integer funcionarioId) {
        validarQuantidade(quantidade);

        EstoqueItemEntity item = buscar(id);
        BigDecimal diferenca = quantidade.subtract(item.getQuantidade()).abs();

        item.setQuantidade(quantidade);
        if (validade != null) {
            item.setValidade(validade);
        }
        itens.save(item);

        if (diferenca.signum() > 0) {
            EstoqueMovimentacaoEntity mov = new EstoqueMovimentacaoEntity();
            mov.setEstoqueItem(item);
            mov.setTipo("ajuste");
            mov.setQuantidade(diferenca);
            mov.setDescricao(observacao);
            if (funcionarioId != null) {
                mov.setFuncionario(funcionarios.findById(funcionarioId).orElse(null));
            }
            movimentacoes.save(mov);
        }
    }

    /**
     * Exclui um item do estoque e todas as movimentações associadas a ele.
     * <p>
     * Primeiro recupera o item pelo identificador, depois remove suas
     * movimentações e, por fim, exclui o próprio item.
     * As operações são executadas dentro de uma única transação.
     *
     * @param id identificador do item que será excluído
     * @throws IllegalArgumentException se o item não for encontrado
     */
    @Transactional
    public void excluir(Integer id) {
        EstoqueItemEntity item = buscar(id);
        movimentacoes.deleteAll(movimentacoes.findByEstoqueItem(item));
        itens.delete(item);
    }

    /**
     * Busca um item de estoque pelo seu identificador.
     *
     * @param id identificador do item procurado
     * @return entidade do item encontrado
     * @throws IllegalArgumentException se não existir item com o
     *         identificador informado
     */
    private EstoqueItemEntity buscar(Integer id) {
        return itens.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Item não encontrado."));
    }

    /**
     * Valida uma quantidade, verificando se foi informada e se não é negativa.
     *
     * @param valor quantidade que será validada
     * @throws IllegalArgumentException se o valor for nulo ou negativo
     */
    private void validarQuantidade(BigDecimal valor) {
        if (valor == null || valor.signum() < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
        }
    }
}