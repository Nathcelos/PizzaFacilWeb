
// ============================================================
// ACESSO AOS ELEMENTOS HTML
// ============================================================

// Busca um elemento HTML pelo seu ID.
const $ = id => document.getElementById(id);


// ============================================================
// FORMATAÇÃO DE VALORES
// ============================================================

// Converte o valor para número e formata como moeda brasileira (R$).
const moeda = valor => Number(valor || 0)
    .toLocaleString("pt-BR", { style: "currency", currency: "BRL" });


// ============================================================
// PREENCHIMENTO DAS TABELAS
// ============================================================

// Recebe o ID do corpo da tabela e a lista de dados que será exibida.
function preencherTabela(id, lista) {
    const corpo = $(id);

    // Limpa o conteúdo anterior da tabela.
    corpo.innerHTML = "";

    // Exibe uma mensagem caso não existam registros no período.
    if (lista.length === 0) {
        corpo.innerHTML = '<tr><td colspan="3">Nenhuma venda no período.</td></tr>';
        return;
    }

    // Cria uma linha para cada item recebido.
    lista.forEach(item => {
        const linha = document.createElement("tr");

        // Adiciona nome, quantidade e total nas células da linha.
        [item.nome, item.quantidade, moeda(item.total)].forEach(dado => {
            const celula = document.createElement("td");
            celula.textContent = dado;
            linha.appendChild(celula);
        });

        // Adiciona a linha ao corpo da tabela.
        corpo.appendChild(linha);
    });
}


// ============================================================
// GERAÇÃO DO RELATÓRIO
// ============================================================

async function gerar() {

    // Monta os parâmetros da consulta com as datas informadas.
    const filtros = new URLSearchParams({
        inicio: $("dataInicial").value,
        fim: $("dataFinal").value
    });

    // Solicita ao back-end os dados do relatório.
    const resposta = await fetch("/api/relatorios?" + filtros);
    const r = await resposta.json();

    // Exibe a mensagem retornada pelo servidor em caso de erro.
    if (!resposta.ok) {
        alert(r.mensagem || "Erro ao gerar o relatório.");
        return;
    }

    // Atualiza os indicadores financeiros e operacionais.
    $("totalVendas").textContent = moeda(r.totalVendas);
    $("totalPedidos").textContent = r.totalPedidos;
    $("ticketMedio").textContent = moeda(r.ticketMedio);
    $("totalCancelados").textContent = r.cancelados;

    // Atualiza os valores de entradas, saídas e saldo.
    $("relatorioEntradas").textContent = moeda(r.entradas);
    $("relatorioSaidas").textContent = moeda(r.saidas);
    $("relatorioSaldo").textContent = moeda(r.entradas - r.saidas);

    // Preenche as tabelas com os produtos vendidos e os pagamentos.
    preencherTabela("listaProdutosVendidos", r.produtos);
    preencherTabela("listaPagamentos", r.pagamentos);
}


// ============================================================
// EVENTOS DOS FILTROS
// ============================================================

// Impede o envio tradicional do formulário e gera o relatório
// utilizando as datas selecionadas.
$("formFiltros").addEventListener("submit", event => {
    event.preventDefault();
    gerar();
});


// ============================================================
// LIMPEZA DOS FILTROS
// ============================================================

// Limpa as datas e gera novamente o relatório sem filtros.
$("limparFiltros").addEventListener("click", () => {
    $("dataInicial").value = "";
    $("dataFinal").value = "";
    gerar();
});


// ============================================================
// IMPRESSÃO DO RELATÓRIO
// ============================================================

// Abre a janela de impressão do navegador.
$("botaoImprimir").addEventListener("click", () => window.print());


// ============================================================
// INICIALIZAÇÃO
// ============================================================

// Gera o relatório automaticamente ao carregar o script.
gerar();
