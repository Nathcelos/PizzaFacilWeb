
package com.nathalia.ProjPizzariaWeb2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller responsável por gerenciar a navegação entre as páginas
 * da aplicação web da pizzaria.
 *
 * <p>Disponibiliza rotas para acessar as diferentes telas do sistema,
 * retornando os nomes dos templates correspondentes a cada página.</p>
 *
 * @author Nathalia
 */
@Controller
public class PaginaController {

    /**
     * Exibe a página inicial de login do sistema.
     *
     * @return nome do template da página de login
     */
    @GetMapping({"/", "/index"})
    public String login() { return "index"; }

    /**
     * Exibe a página inicial do sistema após o acesso.
     *
     * @return nome do template da página inicial
     */
    @GetMapping("/inicio")
    public String inicio() { return "inicio"; }

    /**
     * Exibe a página do menu principal.
     *
     * @return nome do template da página do menu
     */
    @GetMapping("/menu")
    public String menu() { return "menu"; }

    /**
     * Exibe a página de gerenciamento de pedidos.
     *
     * @return nome do template da página de pedidos
     */
    @GetMapping("/pedidos")
    public String pedidos() { return "pedidos"; }

    /**
     * Exibe a página para realizar um novo pedido.
     *
     * @return nome do template da página de novo pedido
     */
    @GetMapping("/novo-pedido")
    public String novoPedido() { return "novo-pedido"; }

    /**
     * Exibe a página de gerenciamento das entregas.
     *
     * @return nome do template da página de entregas
     */
    @GetMapping("/entregas")
    public String entregas() { return "entregas"; }

    /**
     * Exibe a página de gerenciamento dos clientes.
     *
     * @return nome do template da página de clientes
     */
    @GetMapping("/clientes")
    public String clientes() { return "clientes"; }

    /**
     * Exibe a página de gerenciamento do estoque.
     *
     * @return nome do template da página de estoque
     */
    @GetMapping("/estoque")
    public String estoque() { return "estoque"; }

    /**
     * Exibe a página de gerenciamento do cardápio.
     *
     * @return nome do template da página de cardápio
     */
    @GetMapping("/cardapio")
    public String cardapio() { return "cardapio"; }

    /**
     * Exibe a página de gerenciamento dos funcionários.
     *
     * @return nome do template da página de funcionários
     */
    @GetMapping("/funcionarios")
    public String funcionarios() { return "funcionarios"; }

    /**
     * Exibe a página de gerenciamento do caixa.
     *
     * @return nome do template da página do caixa
     */
    @GetMapping("/caixa")
    public String caixa() { return "caixa"; }

    /**
     * Exibe a página de relatórios financeiros.
     *
     * @return nome do template da página de relatórios
     */
    @GetMapping("/relatorios")
    public String relatorios() { return "relatorios"; }
}