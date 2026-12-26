package com.nathalia.ProjPizzariaWeb2.controller;

import com.nathalia.ProjPizzariaWeb2.data.*;
import com.nathalia.ProjPizzariaWeb2.service.Senha;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por gerenciar a autenticação dos usuários
 * no sistema da pizzaria.
 *
 * <p>Realiza a validação das credenciais de acesso, verifica a situação
 * do usuário e do funcionário associado, atualiza senhas antigas para
 * um formato seguro e armazena os dados do funcionário na sessão HTTP.</p>
 *
 * @author Nathalia
 */
@RestController
@RequestMapping("/api")
public class LoginController {

    /** Repositório responsável pelo acesso aos dados dos usuários. */
    private final UsuarioRepository usuarios;

    /** Repositório responsável pelo acesso aos dados dos funcionários. */
    private final FuncionarioRepository funcionarios;

    /**
     * Construtor responsável por inicializar os repositórios utilizados
     * no processo de autenticação.
     *
     * @param usuarios repositório de usuários
     * @param funcionarios repositório de funcionários
     */
    public LoginController(UsuarioRepository usuarios, FuncionarioRepository funcionarios) {
        this.usuarios = usuarios;
        this.funcionarios = funcionarios;
    }

    /**
     * Record que representa os dados necessários para realizar o login.
     *
     * @param usuario nome de usuário utilizado para autenticação
     * @param senha senha informada pelo usuário
     */
    public record LoginRequest(String usuario, String senha) {}

    /**
     * Realiza a autenticação do usuário no sistema.
     *
     * <p>Verifica se o usuário existe e se a senha informada corresponde
     * à senha armazenada. Caso a senha esteja no formato antigo, realiza
     * sua atualização para o formato PBKDF2.</p>
     *
     * <p>Também verifica se o usuário e o funcionário associado estão
     * ativos. Quando a autenticação é realizada com sucesso, armazena
     * o identificador e o cargo do funcionário na sessão HTTP e retorna
     * seus dados básicos.</p>
     *
     * @param dados objeto contendo o nome de usuário e a senha informada
     * @param sessao sessão HTTP utilizada para armazenar os dados
     *               do funcionário autenticado
     * @return resposta HTTP 200 com os dados do funcionário em caso de
     *         autenticação bem-sucedida, ou resposta HTTP 401 caso as
     *         credenciais sejam inválidas ou o funcionário esteja inativo
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest dados, HttpSession sessao) {
        var usuario = usuarios.findByLogin(dados.usuario()).orElse(null);

        if (usuario == null || !Senha.conferir(dados.senha(), usuario.getSenhaHash())) {
            return erro("Usuário ou senha incorretos.");
        }

        // converte a senha antiga (texto puro) no primeiro login
        if (!usuario.getSenhaHash().startsWith("pbkdf2:")) {
            usuario.setSenhaHash(Senha.gerar(dados.senha()));
            usuarios.save(usuario);
        }

        var funcionario = funcionarios.findByUsuario(usuario).orElse(null);

        if (funcionario == null || !usuario.getAtivo()
                || !funcionario.getStatus().equals("ativo")) {
            return erro("Este funcionário está inativo.");
        }

        sessao.setAttribute("funcionarioId", funcionario.getId());
        sessao.setAttribute("cargo", funcionario.getCargo().getNome());

        return ResponseEntity.ok(Map.of(
                "codigo", funcionario.getId(),
                "nome", funcionario.getNome(),
                "usuario", usuario.getLogin(),
                "cargo", funcionario.getCargo().getNome()));
    }

    /**
     * Gera uma resposta de erro de autenticação.
     *
     * <p>Retorna o status HTTP 401 (Unauthorized) acompanhado de uma
     * mensagem explicando o motivo da falha.</p>
     *
     * @param mensagem descrição do erro ocorrido durante a autenticação
     * @return resposta HTTP 401 contendo a mensagem de erro
     */
    private ResponseEntity<?> erro(String mensagem) {
        return ResponseEntity.status(401).body(Map.of("mensagem", mensagem));
    }
}