
package com.nathalia.ProjPizzariaWeb2.controller;

import com.nathalia.ProjPizzariaWeb2.service.CaixaService;
import com.nathalia.ProjPizzariaWeb2.service.RelatorioService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por gerenciar as operações do caixa da pizzaria
 * e disponibilizar relatórios financeiros.
 * 
 * <p>Disponibiliza endpoints para consultar, abrir, movimentar e fechar
 * o caixa, além de gerar relatórios por período.</p>
 *
 * @author Nathalia
 */
@RestController
@RequestMapping("/api")
public class CaixaController {

    /** Serviço responsável pelas operações e regras de negócio do caixa. */
    private final CaixaService caixa;

    /** Serviço responsável pela geração dos relatórios financeiros. */
    private final RelatorioService relatorios;

    /**
     * Construtor responsável por inicializar os serviços utilizados pelo controller.
     *
     * @param caixa serviço de gerenciamento do caixa
     * @param relatorios serviço de geração de relatórios
     */
    public CaixaController(CaixaService caixa, RelatorioService relatorios) {
        this.caixa = caixa;
        this.relatorios = relatorios;
    }

    /**
     * Record que representa os dados necessários para realizar a abertura do caixa.
     *
     * @param responsavel nome da pessoa responsável pela abertura do caixa
     * @param valorInicial valor inicial disponível no caixa
     */
    public record Abertura(String responsavel, BigDecimal valorInicial) {}

    /**
     * Record que representa os dados de uma nova movimentação financeira.
     *
     * @param tipo tipo da movimentação
     * @param descricao descrição da movimentação
     * @param pagamento forma de pagamento utilizada
     * @param valor valor financeiro da movimentação
     */
    public record NovoMovimento(String tipo, String descricao,
            String pagamento, BigDecimal valor) {}

    /**
     * Consulta a situação atual do caixa.
     *
     * @return objeto contendo as informações atuais do caixa
     */
    @GetMapping("/caixa")
    public CaixaService.Caixa consultar() {
        return caixa.consultar();
    }

    /**
     * Realiza a abertura do caixa com os dados informados.
     *
     * @param dados informações do responsável e do valor inicial do caixa
     */
    @PostMapping("/caixa/abrir")
    public void abrir(@RequestBody Abertura dados) {
        caixa.abrir(dados.responsavel(), dados.valorInicial());
    }

    /**
     * Registra uma nova movimentação financeira no caixa.
     *
     * @param m dados referentes ao tipo, descrição, forma de pagamento
     *          e valor da movimentação
     */
    @PostMapping("/caixa/movimentacoes")
    public void movimentar(@RequestBody NovoMovimento m) {
        caixa.movimentar(m.tipo(), m.descricao(), m.pagamento(), m.valor());
    }

    /**
     * Realiza o fechamento do caixa.
     */
    @PostMapping("/caixa/fechar")
    public void fechar() {
        caixa.fechar();
    }

    /**
     * Gera um relatório financeiro considerando o período informado.
     *
     * @param inicio data inicial do período no formato ISO (yyyy-MM-dd);
     *               pode ser nula
     * @param fim data final do período no formato ISO (yyyy-MM-dd);
     *            pode ser nula
     * @return relatório contendo as informações financeiras do período
     */
    @GetMapping("/relatorios")
    public RelatorioService.Relatorio relatorio(
            @RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fim) {
        return relatorios.gerar(data(inicio), data(fim));
    }

    /**
     * Converte uma representação textual de data em um objeto LocalDate.
     *
     * @param texto data no formato ISO (yyyy-MM-dd)
     * @return data convertida ou null caso o texto seja nulo ou vazio
     */
    private LocalDate data(String texto) {
        return texto == null || texto.isBlank() ? null : LocalDate.parse(texto);
    }

    /**
     * Trata exceções do tipo IllegalArgumentException, retornando uma resposta
     * HTTP 400 (Bad Request) com a mensagem do erro.
     *
     * @param erro exceção contendo a mensagem de erro
     * @return resposta HTTP 400 contendo a mensagem da exceção
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> erro(IllegalArgumentException erro) {
        return ResponseEntity.badRequest()
                .body(Map.of("mensagem", erro.getMessage()));
    }
}