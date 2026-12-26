
package com.nathalia.ProjPizzariaWeb2.controller;

import com.nathalia.ProjPizzariaWeb2.service.FuncionarioService;
import com.nathalia.ProjPizzariaWeb2.service.FuncionarioService.Funcionario;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por gerenciar as operações relacionadas aos
 * funcionários da pizzaria.
 *
 * <p>Disponibiliza endpoints para listar, cadastrar, atualizar e alternar
 * o status dos funcionários, além de tratar exceções de validação e
 * integridade dos dados.</p>
 *
 * @author Nathalia
 */
@RestController
@RequestMapping("/api/funcionarios")
public class FuncionarioController {

    /** Serviço responsável pelas operações e regras de negócio dos funcionários. */
    private final FuncionarioService service;

    /**
     * Construtor responsável por inicializar o serviço de funcionários.
     *
     * @param service serviço utilizado para gerenciar os funcionários
     */
    public FuncionarioController(FuncionarioService service) {
        this.service = service;
    }

    /**
     * Lista todos os funcionários cadastrados no sistema.
     *
     * @return lista contendo os funcionários cadastrados
     */
    @GetMapping
    public List<Funcionario> listar() {
        return service.listar();
    }

    /**
     * Realiza o cadastro de um novo funcionário.
     *
     * @param dados objeto contendo as informações do funcionário
     * @return funcionário após a realização do cadastro
     */
    @PostMapping
    public Funcionario cadastrar(@RequestBody Funcionario dados) {
        return service.salvar(null, dados);
    }

    /**
     * Atualiza os dados de um funcionário já cadastrado.
     *
     * @param id identificador do funcionário que será atualizado
     * @param dados objeto contendo as novas informações do funcionário
     * @return funcionário com os dados atualizados
     */
    @PutMapping("/{id}")
    public Funcionario atualizar(@PathVariable Integer id, @RequestBody Funcionario dados) {
        return service.salvar(id, dados);
    }

    /**
     * Alterna o status de um funcionário entre ativo e inativo.
     *
     * @param id identificador do funcionário que terá o status alterado
     */
    @PutMapping("/{id}/status")
    public void alternarStatus(@PathVariable Integer id) {
        service.alternarStatus(id);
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
     * <p>Esse tratamento ocorre quando há tentativa de cadastrar um CPF
     * que já está registrado no sistema.</p>
     *
     * @return resposta HTTP 409 informando o conflito de cadastro
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> erroBanco() {
        return ResponseEntity.status(409)
                .body(Map.of("mensagem", "CPF já cadastrado."));
    }
}