
package com.nathalia.ProjPizzariaWeb2.controller;

import com.nathalia.ProjPizzariaWeb2.data.ClienteEntity;
import com.nathalia.ProjPizzariaWeb2.service.ClienteService;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por gerenciar as operações relacionadas aos clientes
 * da pizzaria.
 *
 * <p>Disponibiliza endpoints para listar, cadastrar, atualizar e excluir
 * clientes, além de tratar exceções relacionadas à validação e integridade
 * dos dados.</p>
 *
 * @author Nathalia
 */
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    /** Serviço responsável pelas operações e regras de negócio dos clientes. */
    private final ClienteService service;

    /**
     * Construtor responsável por inicializar o serviço de clientes.
     *
     * @param service serviço utilizado para gerenciar os dados dos clientes
     */
    public ClienteController(ClienteService service) {
        this.service = service;
    }

    /**
     * Lista todos os clientes cadastrados no sistema.
     *
     * @return lista contendo os clientes cadastrados
     */
    @GetMapping
    public List<ClienteEntity> listar() {
        return service.listar();
    }

    /**
     * Realiza o cadastro de um novo cliente.
     *
     * @param cliente entidade contendo os dados do cliente a ser cadastrado
     * @return entidade do cliente após o cadastro
     */
    @PostMapping
    public ClienteEntity cadastrar(@RequestBody ClienteEntity cliente) {
        return service.cadastrar(cliente);
    }

    /**
     * Atualiza os dados de um cliente já cadastrado.
     *
     * @param id identificador do cliente que será atualizado
     * @param cliente entidade contendo os novos dados do cliente
     * @return entidade do cliente com os dados atualizados
     */
    @PutMapping("/{id}")
    public ClienteEntity atualizar(@PathVariable Integer id,
                                   @RequestBody ClienteEntity cliente) {
        return service.atualizar(id, cliente);
    }

    /**
     * Exclui um cliente com base em seu identificador.
     *
     * @param id identificador do cliente que será excluído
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
     * <p>Ocorre, por exemplo, quando há tentativa de cadastrar um CPF já
     * existente ou excluir um cliente que possui pedidos vinculados.</p>
     *
     * @return resposta HTTP 409 informando o conflito de integridade
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> erroBanco() {
        return ResponseEntity.status(409).body(Map.of("mensagem",
                "CPF já cadastrado ou cliente com pedidos."));
    }
}