
package com.nathalia.ProjPizzariaWeb2.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;

/**
 * Serviço responsável por gerar relatórios gerenciais da pizzaria.
 * <p>
 * Reúne informações dos pedidos e das movimentações do caixa para calcular
 * indicadores como total de vendas, quantidade de pedidos concluídos,
 * ticket médio, pedidos cancelados, produtos vendidos, formas de pagamento,
 * entradas e saídas financeiras em determinado período.
 *
 * @author Nathalia
 */
@Service
public class RelatorioService {

    /** Serviço responsável pelas consultas dos pedidos. */
    private final PedidoService pedidos;

    /** Serviço responsável pelas consultas das movimentações do caixa. */
    private final CaixaService caixa;

    /**
     * Inicializa o serviço com as dependências necessárias para consultar
     * os pedidos e as movimentações financeiras do caixa.
     *
     * @param pedidos serviço de gerenciamento dos pedidos
     * @param caixa serviço de gerenciamento do caixa
     */
    public RelatorioService(PedidoService pedidos, CaixaService caixa) {
        this.pedidos = pedidos;
        this.caixa = caixa;
    }

    /**
     * Representa uma linha de informação consolidada do relatório,
     * utilizada para apresentar quantidades e valores agrupados.
     *
     * @param nome identificação do produto ou da forma de pagamento
     * @param quantidade quantidade total registrada
     * @param total valor financeiro acumulado
     */
    public record Linha(String nome, int quantidade, BigDecimal total) {}

    /**
     * Representa os indicadores e os dados consolidados de um relatório.
     *
     * @param totalVendas valor total das vendas de pedidos concluídos
     * @param totalPedidos quantidade de pedidos concluídos
     * @param ticketMedio valor médio dos pedidos concluídos
     * @param cancelados quantidade de pedidos cancelados
     * @param produtos lista de produtos vendidos e seus valores acumulados
     * @param pagamentos lista de formas de pagamento e seus valores acumulados
     * @param entradas valor total das entradas financeiras do caixa
     * @param saidas valor total das saídas financeiras do caixa
     */
    public record Relatorio(BigDecimal totalVendas, int totalPedidos,
            BigDecimal ticketMedio, int cancelados, List<Linha> produtos,
            List<Linha> pagamentos, BigDecimal entradas, BigDecimal saidas) {}

    /**
     * Valida se o intervalo de datas informado está em ordem cronológica.
     * <p>
     * A validação é realizada somente quando as duas datas são informadas.
     * Caso a data inicial seja posterior à data final, o período é considerado
     * inválido.
     *
     * @param inicio data inicial do período; pode ser nula
     * @param fim data final do período; pode ser nula
     * @throws IllegalArgumentException se a data inicial for posterior
     *         à data final
     */
    public static void validarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new IllegalArgumentException(
                    "A data inicial não pode ser maior que a data final.");
        }
    }

    /**
     * Gera um relatório consolidado considerando o período informado.
     * <p>
     * Filtra os pedidos pelas datas, contabiliza somente os pedidos concluídos
     * no cálculo das vendas, do ticket médio, dos produtos e das formas
     * de pagamento, além de contabilizar separadamente os pedidos cancelados.
     * <p>
     * Também consulta as movimentações do caixa e calcula os valores
     * de entradas e saídas dentro do mesmo período.
     *
     * @param inicio data inicial do período; nula para não limitar o início
     * @param fim data final do período; nula para não limitar o término
     * @return relatório com os indicadores e valores consolidados
     * @throws IllegalArgumentException se a data inicial for posterior
     *         à data final
     */
    public Relatorio gerar(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);

        var doPeriodo = pedidos.listar().stream()
                .filter(p -> dentro(p.data(), inicio, fim)).toList();
        var concluidos = doPeriodo.stream()
                .filter(p -> p.status().equals("Concluído")).toList();
        int cancelados = (int) doPeriodo.stream()
                .filter(p -> p.status().equals("Cancelado")).count();

        BigDecimal vendas = BigDecimal.ZERO;
        Map<String, Linha> produtos = new LinkedHashMap<>();
        Map<String, Linha> formas = new LinkedHashMap<>();

        for (var pedido : concluidos) {
            vendas = vendas.add(pedido.valor());
            somar(formas, pedido.pagamento(), 1, pedido.valor());
            for (var item : pedido.itens()) {
                somar(produtos, item.nome(), item.quantidade(), item.total());
            }
        }

        BigDecimal ticket = concluidos.isEmpty() ? BigDecimal.ZERO
                : vendas.divide(BigDecimal.valueOf(concluidos.size()),
                        2, java.math.RoundingMode.HALF_UP);

        BigDecimal entradas = BigDecimal.ZERO;
        BigDecimal saidas = BigDecimal.ZERO;
        for (var m : caixa.consultar().movimentacoes()) {
            if (dentro(m.data(), inicio, fim)) {
                if (m.tipo().equals("entrada")) {
                    entradas = entradas.add(m.valor());
                } else {
                    saidas = saidas.add(m.valor());
                }
            }
        }

        return new Relatorio(vendas, concluidos.size(), ticket, cancelados,
                List.copyOf(produtos.values()), List.copyOf(formas.values()),
                entradas, saidas);
    }

    /**
     * Soma uma quantidade e um valor ao agrupamento correspondente no mapa.
     * <p>
     * Se o nome ainda não existir no mapa, cria uma nova linha.
     * Caso já exista, atualiza a quantidade e o valor acumulado,
     * preservando o agrupamento pelo nome informado.
     *
     * @param mapa mapa que armazena as linhas consolidadas
     * @param nome identificação utilizada para agrupar os registros
     * @param qtd quantidade que será adicionada
     * @param valor valor financeiro que será acumulado
     */
    private void somar(Map<String, Linha> mapa, String nome, int qtd, BigDecimal valor) {
        mapa.merge(nome, new Linha(nome, qtd, valor), (a, b) -> new Linha(nome,
                a.quantidade() + b.quantidade(), a.total().add(b.total())));
    }

    /**
     * Verifica se uma data está dentro do período informado.
     * <p>
     * Converte a data textual para {@link LocalDate} e compara com os limites
     * do período. Quando uma das datas limite é nula, considera o intervalo
     * sem restrição naquele limite. As datas inicial e final são inclusivas.
     *
     * @param data data que será verificada, no formato ISO (yyyy-MM-dd)
     * @param inicio data inicial do período; pode ser nula
     * @param fim data final do período; pode ser nula
     * @return {@code true} se a data estiver dentro do período;
     *         {@code false} caso contrário
     * @throws java.time.format.DateTimeParseException se a data não estiver
     *         em um formato reconhecido por {@link LocalDate#parse(CharSequence)}
     */
    private boolean dentro(String data, LocalDate inicio, LocalDate fim) {
        LocalDate dia = LocalDate.parse(data);
        return (inicio == null || !dia.isBefore(inicio))
                && (fim == null || !dia.isAfter(fim));
    }
}