
package com.nathalia.ProjPizzariaWeb2.controller;

import com.nathalia.ProjPizzariaWeb2.service.PedidoService;
import com.nathalia.ProjPizzariaWeb2.service.PedidoService.NovoPedido;
import com.nathalia.ProjPizzariaWeb2.service.PedidoService.Pedido;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por gerenciar as operações relacionadas aos
 * pedidos da pizzaria.
 *
 * <p>Disponibiliza endpoints para listar, consultar, cadastrar, atualizar
 * e alterar o status dos pedidos, identificando também o funcionário
 * responsável pelas operações por meio da sessão HTTP.</p>
 *
 * @author Nathalia
 */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    /** Serviço responsável pelas operações e regras de negócio dos pedidos. */
    private final PedidoService service;

    /**
     * Construtor responsável por inicializar o serviço de pedidos.
     *
     * @param service serviço utilizado para gerenciar os pedidos
     */
    public PedidoController(PedidoService service) {
        this.service = service;
    }

    /**
     * Record que representa os dados necessários para atualizar o status
     * de um pedido.
     *
     * @param status novo status que será atribuído ao pedido
     */
    public record NovoStatus(String status) {}

    /**
     * Lista todos os pedidos cadastrados no sistema.
     *
     * @return lista contendo os pedidos cadastrados
     */
    @GetMapping
    public List<Pedido> listar() {
        return service.listar();
    }

    /**
     * Busca um pedido específico com base em seu identificador.
     *
     * @param id identificador do pedido que será consultado
     * @return pedido correspondente ao identificador informado
     */
    @GetMapping("/{id}")
    public Pedido buscar(@PathVariable Integer id) {
        return service.buscarPorNumero(id);
    }

    /**
     * Realiza o cadastro de um novo pedido, associando-o ao funcionário
     * identificado na sessão HTTP.
     *
     * @param dados objeto contendo as informações do novo pedido
     * @param sessao sessão HTTP utilizada para identificar o funcionário
     *               responsável pelo cadastro
     * @return pedido após a realização do cadastro
     */
    @PostMapping
    public Pedido cadastrar(@RequestBody NovoPedido dados, HttpSession sessao) {
        return service.salvar(null, dados, funcionario(sessao));
    }

    /**
     * Atualiza os dados de um pedido já cadastrado, registrando o funcionário
     * responsável pela operação.
     *
     * @param id identificador do pedido que será atualizado
     * @param dados objeto contendo as novas informações do pedido
     * @param sessao sessão HTTP utilizada para identificar o funcionário
     *               responsável pela atualização
     * @return pedido com os dados atualizados
     */
    @PutMapping("/{id}")
    public Pedido atualizar(@PathVariable Integer id, @RequestBody NovoPedido dados,
                            HttpSession sessao) {
        return service.salvar(id, dados, funcionario(sessao));
    }

    /**
     * Altera o status de um pedido, identificando o funcionário responsável
     * pela operação.
     *
     * @param id identificador do pedido que terá o status alterado
     * @param dados objeto contendo o novo status do pedido
     * @param sessao sessão HTTP utilizada para identificar o funcionário
     *               responsável pela alteração
     */
    @PutMapping("/{id}/status")
    public void status(@PathVariable Integer id, @RequestBody NovoStatus dados,
                       HttpSession sessao) {
        service.alterarStatus(id, dados.status(), funcionario(sessao));
    }

    /**
     * Recupera o identificador do funcionário armazenado na sessão HTTP.
     *
     * @param sessao sessão HTTP que contém os dados do funcionário autenticado
     * @return identificador do funcionário associado à sessão
     */
    private Integer funcionario(HttpSession sessao) {
        return (Integer) sessao.getAttribute("funcionarioId");
    }

    /**
     * Trata exceções de validação, retornando uma resposta HTTP 400
     * (Bad Request) com a mensagem correspondente ao erro.
     *
     * @param erro exceção contendo a mensagem de validação
     * @return resposta HTTP 400 contendo a mensagem do erro
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> erro(IllegalArgumentException erro) {
        return ResponseEntity.badRequest()
                .body(Map.of("mensagem", erro.getMessage()));
    }
}