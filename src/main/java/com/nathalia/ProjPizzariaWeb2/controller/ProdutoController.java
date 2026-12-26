
package com.nathalia.ProjPizzariaWeb2.controller;

import com.nathalia.ProjPizzariaWeb2.service.ProdutoService;
import com.nathalia.ProjPizzariaWeb2.service.ProdutoService.Produto;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por gerenciar as operações relacionadas aos
 * produtos cadastrados no sistema da pizzaria.
 *
 * <p>Disponibiliza endpoints para listar, cadastrar, atualizar e excluir
 * produtos, além de tratar exceções de validação e integridade dos dados.</p>
 *
 * @author Nathalia
 */
@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    /** Serviço responsável pelas operações e regras de negócio dos produtos. */
    private final ProdutoService service;

    /**
     * Construtor responsável por inicializar o serviço de produtos.
     *
     * @param service serviço utilizado para gerenciar os produtos
     */
    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    /**
     * Lista todos os produtos cadastrados no sistema.
     *
     * @return lista contendo os produtos cadastrados
     */
    @GetMapping
    public List<Produto> listar() {
        return service.listar();
    }

    /**
     * Realiza o cadastro de um novo produto.
     *
     * @param dados objeto contendo as informações do produto a ser cadastrado
     * @return produto após a realização do cadastro
     */
    @PostMapping
    public Produto cadastrar(@RequestBody Produto dados) {
        return service.salvar(null, dados);
    }

    /**
     * Atualiza os dados de um produto já cadastrado.
     *
     * @param id identificador do produto que será atualizado
     * @param dados objeto contendo as novas informações do produto
     * @return produto com os dados atualizados
     */
    @PutMapping("/{id}")
    public Produto atualizar(@PathVariable Integer id, @RequestBody Produto dados) {
        return service.salvar(id, dados);
    }

    /**
     * Exclui um produto com base em seu identificador.
     *
     * @param id identificador do produto que será excluído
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

    /**
     * Trata violações de integridade dos dados no banco de dados,
     * retornando uma resposta HTTP 409 (Conflict).
     *
     * <p>Esse tratamento ocorre quando há tentativa de cadastrar um produto
     * repetido ou excluir um produto que já está associado a um pedido.</p>
     *
     * @return resposta HTTP 409 contendo a mensagem do conflito
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> erroBanco() {
        return ResponseEntity.status(409).body(Map.of("mensagem",
                "Produto repetido ou já usado em um pedido."));
    }
}