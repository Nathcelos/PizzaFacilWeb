
package com.nathalia.ProjPizzariaWeb2.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Controla o acesso às rotas da aplicação de acordo com o cargo
 * do usuário autenticado.
 *
 * Implementa um interceptor do Spring para verificar as permissões
 * antes que cada requisição seja processada.
 *
 * @author Nathalia
 */
@Configuration
public class ControleAcesso implements WebMvcConfigurer, HandlerInterceptor {

    /**
     * Registra o interceptor nas rotas da aplicação.
     *
     * Protege as rotas da API e as páginas iniciais, deixando
     * a rota de login livre de verificação.
     *
     * @param registro registro utilizado para configurar os interceptors
     */
    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(this)
                .addPathPatterns("/api/**", "/", "/index")
                .excludePathPatterns("/api/login");
    }

    /**
     * Verifica se o usuário possui autorização para acessar a rota solicitada.
     *
     * Encerra a sessão ao retornar para as páginas iniciais.
     * Nas rotas da API, verifica se existe um cargo autenticado
     * e se ele possui permissão para executar a operação.
     *
     * @param pedido requisição HTTP recebida
     * @param resposta resposta HTTP enviada ao cliente
     * @param destino objeto responsável pelo processamento da requisição
     * @return true se o acesso for permitido ou false se for negado
     * @throws IOException caso ocorra um erro ao escrever a resposta HTTP
     */
    @Override
    public boolean preHandle(HttpServletRequest pedido,
            HttpServletResponse resposta, Object destino) throws IOException {

        String rota = pedido.getRequestURI();
        HttpSession sessao = pedido.getSession(false);

        // Voltar para a tela de login encerra a sessão anterior.
        if (!rota.startsWith("/api/")) {
            if (sessao != null) {
                sessao.invalidate();
            }
            return true;
        }

        // Recupera o cargo armazenado na sessão do usuário.
        String cargo = sessao == null ? null
                : (String) sessao.getAttribute("cargo");

        // Bloqueia requisições de usuários que não estão autenticados.
        if (cargo == null) {
            return negar(resposta, 401, "Faça login para continuar.");
        }

        // Verifica se o cargo possui permissão para acessar a rota.
        if (!permitido(cargo, pedido.getMethod(), rota)) {
            return negar(resposta, 403, "Acesso negado para o seu cargo.");
        }

        return true;
    }

    /**
     * Verifica as permissões de acesso de acordo com o cargo,
     * o método HTTP e a rota solicitada.
     *
     * O gerente possui acesso completo. Os demais cargos possuem
     * permissões específicas para cada funcionalidade do sistema.
     *
     * @param cargo cargo do usuário autenticado
     * @param metodo método HTTP utilizado na requisição
     * @param rota endereço da rota solicitada
     * @return true se o acesso for permitido ou false caso contrário
     */
    private boolean permitido(String cargo, String metodo, String rota) {
        boolean consulta = metodo.equals("GET");

        return switch (cargo) {
            case "gerente" -> true;
            case "atendente" -> rota.startsWith("/api/pedidos")
                    || rota.startsWith("/api/clientes")
                    || rota.startsWith("/api/caixa")
                    || (consulta && rota.startsWith("/api/produtos"));
            case "cozinheiro" -> (consulta && rota.startsWith("/api/pedidos"))
                    || (consulta && rota.startsWith("/api/estoque"))
                    || rota.matches("/api/pedidos/\\d+/status")
                    || rota.matches("/api/estoque/\\d+/ajuste");
            case "entregador" -> (consulta && rota.startsWith("/api/pedidos"))
                    || rota.matches("/api/pedidos/\\d+/status");
            default -> false;
        };
    }

    /**
     * Envia uma resposta JSON informando que o acesso foi negado.
     *
     * @param resposta resposta HTTP utilizada para retornar a mensagem
     * @param status código HTTP da resposta, como 401 ou 403
     * @param mensagem descrição do motivo da negação
     * @return sempre false, indicando que a requisição deve ser interrompida
     * @throws IOException caso ocorra um erro ao escrever a resposta
     */
    private boolean negar(HttpServletResponse resposta, int status,
            String mensagem) throws IOException {

        resposta.setStatus(status);
        resposta.setContentType("application/json;charset=UTF-8");
        resposta.getWriter().write("{\"mensagem\":\"" + mensagem + "\"}");

        return false;
    }
}