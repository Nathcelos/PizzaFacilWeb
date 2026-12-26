
// ============================================================
// DADOS DO USUÁRIO LOGADO
// ============================================================

// Recupera os dados do usuário armazenados na sessão.
// Caso não exista uma sessão, retorna null.
const usuarioInicio = JSON.parse(
    sessionStorage.getItem("pizzaFacil_usuario") || "null"
);


// ============================================================
// FUNÇÕES AUXILIARES
// ============================================================

// Realiza uma requisição à API e retorna a resposta em formato JSON.
const buscar = async url => (await fetch(url)).json();

// Formata valores numéricos como moeda brasileira (R$).
const moeda = valor => Number(valor || 0)
    .toLocaleString("pt-BR", { style: "currency", currency: "BRL" });

// Converte uma data do formato AAAA-MM-DD para DD/MM/AAAA.
const formatarData = data => data.split("-").reverse().join("/");


// ============================================================
// PROTEÇÃO DE TEXTOS HTML
// ============================================================

// Substitui caracteres especiais por entidades HTML.
// Ajuda a evitar que textos recebidos da API sejam interpretados
// como código HTML ao serem inseridos na página.
function escapar(texto) {
    return String(texto ?? "").replace(/[&<>"']/g, c => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;",
        '"': "&quot;", "'": "&#039;"
    })[c]);
}


// ============================================================
// GERAÇÃO DOS CARTÕES DO PAINEL
// ============================================================

// Recebe um título e uma lista de indicadores.
// Cada indicador contém um nome e seu respectivo valor.
function cartoes(titulo, lista) {
    return `<section><h2>${titulo}</h2><div class="dashboard-cards">
        ${lista.map(([nome, valor]) =>
            `<article class="card"><h3>${nome}</h3><p>${valor}</p></article>`
        ).join("")}
    </div></section>`;
}


// ============================================================
// GERAÇÃO DAS TABELAS
// ============================================================

// Recebe o título, os cabeçalhos e as linhas da tabela.
// Caso não existam registros, exibe uma mensagem informativa.
function tabela(titulo, cabecalhos, linhas) {
    const corpo = linhas.length
        ? linhas.map(linha => `<tr>${linha.map(dado =>
              `<td>${escapar(dado)}</td>`).join("")}</tr>`).join("")
        : `<tr><td colspan="${cabecalhos.length}">Nenhum registro encontrado.</td></tr>`;

    return `<section><h2>${titulo}</h2><div style="overflow-x:auto;"><table>
        <thead><tr>${cabecalhos.map(c => `<th>${c}</th>`).join("")}</tr></thead>
        <tbody>${corpo}</tbody>
    </table></div></section>`;
}


// ============================================================
// GERAÇÃO DOS AVISOS
// ============================================================

// Monta uma seção com uma lista de mensagens informativas.
function avisos(mensagens) {
    return `<section><h2>Avisos</h2>
        <ul>${mensagens.map(m => `<li>${m}</li>`).join("")}</ul></section>`;
}


// ============================================================
// MONTAGEM DO PAINEL INICIAL
// ============================================================

async function montarPainel() {

    // Identifica o cargo do usuário para definir quais informações
    // e indicadores serão exibidos no painel.
    const cargo = usuarioInicio.cargo;

    // Busca todos os pedidos cadastrados.
    const pedidos = await buscar("/api/pedidos");

    // Obtém a data atual no formato AAAA-MM-DD.
    const hoje = new Date().toLocaleDateString("en-CA");

    // Filtra os pedidos realizados na data atual.
    const deHoje = pedidos.filter(p => p.data === hoje);

    // Função auxiliar para filtrar pedidos por um ou mais status.
    const com = (lista, ...status) => lista.filter(p => status.includes(p.status));

    // Ordena os pedidos pelo número, do mais recente para o mais antigo,
    // e seleciona os cinco primeiros.
    const recentes = [...pedidos].sort((a, b) => b.numero - a.numero).slice(0, 5);

    // Prepara os dados dos pedidos recentes para exibição na tabela.
    const linhasRecentes = recentes.map(p =>
        [p.numero, p.cliente, p.status, formatarData(p.data)]);

    // Define os cabeçalhos utilizados na tabela de pedidos.
    const colunas = ["Nº Pedido", "Cliente", "Status", "Data"];

    // Variáveis que armazenam a mensagem de boas-vindas
    // e o conteúdo HTML específico de cada cargo.
    let mensagem = "";
    let html = "";


    // ========================================================
    // PAINEL DO GERENTE
    // ========================================================

    if (cargo === "gerente") {

        // Busca os dados necessários para montar o resumo gerencial.
        const clientes = await buscar("/api/clientes");
        const estoque = await buscar("/api/estoque");
        const caixa = await buscar("/api/caixa");

        // Identifica os produtos cuja quantidade está no limite
        // ou abaixo do estoque mínimo configurado.
        const baixo = estoque.filter(
            i => Number(i.quantidade) <= Number(i.estoqueMinimo));

        // Soma as movimentações de entrada referentes às vendas
        // realizadas hoje, considerando a descrição da movimentação.
        const vendas = caixa.movimentacoes
            .filter(m => m.data === hoje && m.descricao.startsWith("Venda do pedido"))
            .reduce((total, m) => total + Number(m.valor), 0);

        // Define a mensagem e monta os cartões, tabelas e avisos.
        mensagem = "Confira o resumo da sua pizzaria.";
        html = cartoes("Resumo do dia", [
                ["Vendas do dia", moeda(vendas)],
                ["Pedidos hoje", deHoje.length],
                ["Clientes cadastrados", clientes.length],
                ["Itens com estoque baixo", baixo.length]
            ]) +
            tabela("Pedidos recentes", colunas, linhasRecentes) +
            tabela("Produtos com estoque baixo", ["Produto", "Quantidade restante"],
                baixo.map(i => [i.nome, `${i.quantidade} ${i.unidade}`])) +
            avisos([
                `${com(deHoje, "Concluído").length} pedido(s) concluído(s) hoje.`,
                `${com(deHoje, "Cancelado").length} pedido(s) cancelado(s) hoje.`
            ]);
    }


    // ========================================================
    // PAINEL DO ATENDENTE
    // ========================================================

    if (cargo === "atendente") {

        // Busca os clientes cadastrados.
        const clientes = await buscar("/api/clientes");

        // Considera em andamento os pedidos que ainda não foram
        // concluídos nem cancelados.
        const andamento = pedidos.filter(
            p => !["Concluído", "Cancelado"].includes(p.status));

        // Define a mensagem e monta os indicadores e informações.
        mensagem = "Confira os pedidos e acompanhe os atendimentos.";
        html = cartoes("Resumo do atendimento", [
                ["Pedidos hoje", deHoje.length],
                ["Pedidos em andamento", andamento.length],
                ["Clientes cadastrados", clientes.length]
            ]) +
            tabela("Pedidos recentes", colunas, linhasRecentes) +
            avisos([`${andamento.length} pedido(s) aguardando acompanhamento.`]);
    }


    // ========================================================
    // PAINEL DO COZINHEIRO
    // ========================================================

    if (cargo === "cozinheiro") {

        // Separa os pedidos que aguardam confirmação ou estão confirmados.
        const pendentes = com(pedidos, "Aguardando confirmação", "Confirmado");

        // Separa os pedidos que já estão em preparo.
        const preparo = com(pedidos, "Em preparo");

        // Define a mensagem e monta o resumo da cozinha.
        mensagem = "Acompanhe os pedidos que precisam ser preparados.";
        html = cartoes("Resumo da cozinha", [
                ["Pedidos pendentes", pendentes.length],
                ["Pedidos em preparo", preparo.length]
            ]) +
            tabela("Pedidos recentes", ["Nº Pedido", "Itens", "Status", "Data"],
                recentes.map(p => [p.numero,
                    p.itens.map(i => `${i.quantidade}x ${i.nome}`).join(", "),
                    p.status, formatarData(p.data)])) +
            avisos([`${pendentes.length} pedido(s) aguardando preparo.`,
                    `${preparo.length} pedido(s) em preparo.`]);
    }


    // ========================================================
    // PAINEL DO ENTREGADOR
    // ========================================================

    if (cargo === "entregador") {

        // Filtra somente os pedidos cuja modalidade é Delivery.
        const entregas = pedidos.filter(p => p.entrega === "Delivery");

        // Considera pendentes as entregas prontas ou que já saíram
        // para entrega.
        const pendentes = com(entregas, "Pronto", "Saiu para entrega");

        // Define a mensagem e monta os indicadores e a tabela.
        mensagem = "Confira as entregas disponíveis para você.";
        html = cartoes("Resumo das entregas", [
                ["Entregas pendentes", pendentes.length],
                ["Entregas concluídas", com(entregas, "Concluído").length]
            ]) +
            tabela("Entregas pendentes", ["Nº Pedido", "Cliente", "Endereço", "Status"],
                pendentes.map(p => [p.numero, p.cliente,
                    `${p.endereco}, ${p.numeroEndereco} - ${p.bairro}`, p.status])) +
            avisos([`${pendentes.length} entrega(s) pendente(s).`]);
    }


    // ========================================================
    // ATUALIZAÇÃO DOS ELEMENTOS HTML
    // ========================================================

    // Exibe o nome do usuário no título de boas-vindas.
    document.getElementById("tituloInicio").textContent =
        `Olá, ${usuarioInicio.nome}!`;

    // Atualiza a mensagem de orientação do painel.
    document.getElementById("mensagemInicio").textContent = mensagem;

    // Insere o conteúdo HTML montado conforme o cargo do usuário.
    document.getElementById("painelInicio").innerHTML = html;
}


// ============================================================
// INICIALIZAÇÃO DO PAINEL
// ============================================================

// Verifica se existe um usuário armazenado na sessão.
// Caso exista, inicia a montagem do painel personalizado.
if (usuarioInicio) {
    montarPainel();
}