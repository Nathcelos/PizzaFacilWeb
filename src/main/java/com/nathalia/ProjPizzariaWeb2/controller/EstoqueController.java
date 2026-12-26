
package com.nathalia.ProjPizzariaWeb2.controller;

import com.nathalia.ProjPizzariaWeb2.data.EstoqueItemEntity;
import com.nathalia.ProjPizzariaWeb2.service.EstoqueService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por gerenciar as operações relacionadas ao estoque
 * da pizzaria.
 *
 * <p>Disponibiliza endpoints para listar, cadastrar, atualizar, ajustar e
 * excluir itens do estoque.</p>
 *
 * @author Nathalia
 */
@RestController
@RequestMapping("/api/estoque")
public class EstoqueController {

    /** Serviço responsável pelas operações e regras de negócio do estoque. */
    private final EstoqueService service;

    /**
     * Construtor responsável por inicializar o serviço de estoque.
     *
     * @param service serviço utilizado para gerenciar os itens do estoque
     */
    public EstoqueController(EstoqueService service) {
        this.service = service;
    }

    /**
     * Record que representa os dados necessários para realizar um ajuste
     * na quantidade de um item do estoque.
     *
     * @param quantidade quantidade a ser informada no ajuste
     * @param validade data de validade do item
     * @param observacao descrição ou justificativa do ajuste realizado
     */
    public record Ajuste(BigDecimal quantidade, LocalDate validade, String observacao) {}

    /**
     * Lista todos os itens cadastrados no estoque.
     *
     * @return lista contendo os itens do estoque
     */
    @GetMapping
    public List<EstoqueItemEntity> listar() {
        return service.listar();
    }

    /**
     * Realiza o cadastro de um novo item no estoque.
     *
     * @param item entidade contendo os dados do item a ser cadastrado
     * @return entidade do item após o cadastro
     */
    @PostMapping
    public EstoqueItemEntity cadastrar(@RequestBody EstoqueItemEntity item) {
        return service.salvar(null, item);
    }

    /**
     * Atualiza os dados de um item já cadastrado no estoque.
     *
     * @param id identificador do item que será atualizado
     * @param item entidade contendo os novos dados do item
     * @return entidade do item após a atualização
     */
    @PutMapping("/{id}")
    public EstoqueItemEntity atualizar(@PathVariable Integer id,
                                       @RequestBody EstoqueItemEntity item) {
        return service.salvar(id, item);
    }

    /**
     * Realiza um ajuste na quantidade e na validade de um item do estoque,
     * registrando também a observação e o funcionário responsável pela operação.
     *
     * @param id identificador do item que receberá o ajuste
     * @param dados informações referentes à quantidade, validade e observação
     * @param sessao sessão HTTP utilizada para identificar o funcionário
     *               responsável pelo ajuste
     */
    @PutMapping("/{id}/ajuste")
    public void ajustar(@PathVariable Integer id, @RequestBody Ajuste dados,
                        HttpSession sessao) {
        service.ajustar(id, dados.quantidade(), dados.validade(), dados.observacao(),
                (Integer) sessao.getAttribute("funcionarioId"));
    }

    /**
     * Exclui um item do estoque com base em seu identificador.
     *
     * @param id identificador do item que será excluído
     */
    @DeleteMapping("/{id}")
    public void excluir(@PathVariable Integer id) {
        service.excluir(id);
    }

    /**
     * Trata exceções de validação, retornando uma resposta HTTP 400
     * (Bad Request) com a mensagem correspondente ao erro.
     *
     * @param erro exceção contendo a mensagem de validação
     * @return resposta HTTP 400 contendo a mensagem do erro
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> erroValidacao(IllegalArgumentException erro) {
        return ResponseEntity.badRequest()
                .body(Map.of("mensagem", erro.getMessage()));
    }
}