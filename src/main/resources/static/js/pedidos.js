
// ============================================================
// ACESSO AOS ELEMENTOS HTML
// ============================================================

// Função auxiliar para localizar elementos pelo ID.
const $ = id => document.getElementById(id);

// Referência à tabela onde os pedidos serão exibidos.
const listaPedidos = $("listaPedidos");


// ============================================================
// IDENTIFICAÇÃO DO USUÁRIO E PERMISSÕES
// ============================================================

// Recupera o cargo do usuário armazenado na sessão.
const cargo = JSON.parse(
    sessionStorage.getItem("pizzaFacil_usuario") || "null"
)?.cargo;

// Define quais cargos podem realizar operações de atendimento.
const podeAtender = cargo === "gerente" || cargo === "atendente";

// Lista dos status disponíveis para alteração dos pedidos.
const statusPedidos = ["Confirmado", "Em preparo", "Pronto",
                       "Saiu para entrega", "Concluído"];


// ============================================================
// VARIÁVEIS DE CONTROLE
// ============================================================

// Armazena os pedidos carregados da API.
let pedidos = [];


// ============================================================
// COMUNICAÇÃO COM A API / BACK-END
// ============================================================

// Executa requisições HTTP e trata as respostas do servidor.
// Parâmetros:
// - url: endereço da API.
// - metodo: método HTTP (GET, POST, PUT etc.).
// - corpo: dados enviados ao servidor, quando necessário.
async function chamarApi(url, metodo = "GET", corpo) {
    const resposta = await fetch(url, {
        method: metodo,
        headers: { "Content-Type": "application/json" },
        body: corpo ? JSON.stringify(corpo) : undefined
    });

    // Converte a resposta em texto e depois em JSON, se houver conteúdo.
    const texto = await resposta.text();
    const dados = texto ? JSON.parse(texto) : null;

    // Exibe a mensagem retornada pela API quando ocorre um erro.
    if (!resposta.ok) {
        alert(dados?.mensagem || "Erro ao acessar o servidor.");
        throw new Error("Erro " + resposta.status);
    }

    return dados;
}


// ============================================================
// FORMATAÇÃO DE VALORES
// ============================================================

// Converte um valor numérico para o formato de moeda brasileira (R$).
const moeda = valor => Number(valor || 0)
    .toLocaleString("pt-BR", { style: "currency", currency: "BRL" });

// Converte uma data do formato AAAA-MM-DD para DD/MM/AAAA.
const formatarData = data => data.split("-").reverse().join("/");


// ============================================================
// CARREGAMENTO DOS PEDIDOS
// ============================================================

// Busca os pedidos cadastrados e atualiza a listagem e o resumo.
async function carregar() {
    pedidos = await chamarApi("/api/pedidos");

    pesquisar();
    mostrarResumo();
}


// ============================================================
// ALTERAÇÃO DO STATUS DO PEDIDO
// ============================================================

// Envia a alteração de status para a API e atualiza os dados
// exibidos na página após a confirmação do servidor.
async function mudarStatus(pedido, status) {
    await chamarApi(`/api/pedidos/${pedido.numero}/status`, "PUT", { status });
    await carregar();
}


// ============================================================
// DEFINIÇÃO DAS AÇÕES POR PEDIDO
// ============================================================

// Define quais botões serão exibidos para cada pedido,
// considerando o cargo do usuário e o status atual.
function acoes(p) {

    // A visualização dos detalhes está disponível para todos.
    const lista = [["Visualizar", () => visualizar(p)]];

    // Considera aberto o pedido que ainda não foi concluído ou cancelado.
    const aberto = p.status !== "Concluído" && p.status !== "Cancelado";


    // --------------------------------------------------------
    // AÇÕES DO COZINHEIRO
    // --------------------------------------------------------

    // Permite iniciar o preparo de pedidos confirmados.
    if (cargo === "cozinheiro" && p.status === "Confirmado") {
        lista.push(["Iniciar preparo", () => mudarStatus(p, "Em preparo")]);
    }

    // Permite finalizar o preparo de pedidos em andamento.
    if (cargo === "cozinheiro" && p.status === "Em preparo") {
        lista.push(["Finalizar preparo", () => mudarStatus(p, "Pronto")]);
    }


    // --------------------------------------------------------
    // AÇÕES DO GERENTE E DO ATENDENTE
    // --------------------------------------------------------

    // Enquanto o pedido estiver aberto, gerente e atendente
    // podem editar, alterar o status ou cancelar o pedido.
    if (podeAtender && aberto) {
        lista.push(
            ["Editar", () => window.location.href = "novo-pedido?editar=" + p.numero],
            ["Alterar status", () => escolherStatus(p)],
            ["Cancelar", () => cancelar(p)]
        );
    }

    return lista;
}


// ============================================================
// EXIBIÇÃO DOS PEDIDOS NA TABELA
// ============================================================

// Monta as linhas da tabela com os dados e as ações disponíveis.
function mostrar(lista) {
    listaPedidos.innerHTML = "";

    // Exibe uma mensagem quando nenhum pedido é encontrado.
    if (lista.length === 0) {
        listaPedidos.innerHTML =
            '<tr><td colspan="7">Nenhum pedido encontrado.</td></tr>';
        return;
    }

    lista.forEach(p => {
        const linha = document.createElement("tr");

        // Preenche as colunas com os principais dados do pedido.
        [p.numero, p.cliente, formatarData(p.data), moeda(p.valor),
         p.entrega, p.status].forEach(dado => {
            const celula = document.createElement("td");
            celula.textContent = dado;
            linha.appendChild(celula);
        });

        // Cria a coluna destinada aos botões de ação.
        const celulaAcoes = document.createElement("td");

        // Adiciona somente as ações permitidas para aquele pedido.
        acoes(p).forEach(([texto, funcao]) => {
            const botao = document.createElement("button");
            botao.type = "button";
            botao.textContent = texto;

            // Associa o evento de clique à ação correspondente.
            botao.addEventListener("click", funcao);

            celulaAcoes.appendChild(botao);
        });

        linha.appendChild(celulaAcoes);
        listaPedidos.appendChild(linha);
    });
}


// ============================================================
// PESQUISA E FILTRO DE PEDIDOS
// ============================================================

// Filtra os pedidos pelo número, nome do cliente e status selecionado.
function pesquisar() {
    const termo = $("buscarPedido").value.trim().toLowerCase();
    const status = $("filtroStatusPedido").value;

    mostrar(pedidos.filter(p =>
        (p.numero + " " + p.cliente).toLowerCase().includes(termo) &&
        (!status || p.status === status)
    ));
}


// ============================================================
// VISUALIZAÇÃO DOS DETALHES DO PEDIDO
// ============================================================

// Exibe as informações completas do pedido em uma janela de alerta.
function visualizar(p) {

    // Organiza os itens em uma lista com quantidade e nome.
    const itens = p.itens.map(i => `${i.quantidade}x ${i.nome}`).join("\n");

    // Apresenta os dados do cliente, produtos, entrega,
    // pagamento, observações, valor e status do pedido.
    alert(
        `PEDIDO ${p.numero}\n\nCliente: ${p.cliente}\nTelefone: ${p.telefone}\n` +
        `Data: ${formatarData(p.data)}\nItens:\n${itens}\n\n` +
        `Entrega: ${p.entrega}\n` +
        `Endereço: ${p.endereco ? p.endereco + ", " + p.numeroEndereco : "-"}\n` +
        `Pagamento: ${p.pagamento}\nObservações: ${p.observacoes || "Nenhuma"}\n` +
        `Valor: ${moeda(p.valor)}\nStatus: ${p.status}`
    );
}


// ============================================================
// ESCOLHA DE UM NOVO STATUS
// ============================================================

// Permite selecionar um novo status por meio de uma janela de entrada.
async function escolherStatus(p) {

    // Remove da lista o status que o pedido já possui.
    const opcoes = statusPedidos.filter(s => s !== p.status);

    // Exibe as opções disponíveis numeradas.
    const escolha = prompt(
        `Status atual: ${p.status}\n\nDigite o número do novo status:\n` +
        opcoes.map((s, i) => `${i + 1} - ${s}`).join("\n")
    );

    // Interrompe a operação caso o usuário cancele.
    if (escolha === null) return;

    // Converte a opção informada para o status correspondente.
    const status = opcoes[Number(escolha) - 1];

    // Valida a opção escolhida.
    if (!status) {
        alert("Opção inválida!");
        return;
    }

    // Envia a alteração para a API.
    await mudarStatus(p, status);
}


// ============================================================
// CANCELAMENTO DE PEDIDOS
// ============================================================

// Solicita confirmação antes de cancelar o pedido selecionado.
async function cancelar(p) {
    if (confirm(`Deseja cancelar o pedido ${p.numero}?`)) {
        await mudarStatus(p, "Cancelado");
    }
}


// ============================================================
// RESUMO DOS PEDIDOS
// ============================================================

// Calcula e exibe os principais indicadores da tela de pedidos.
function mostrarResumo() {
    const agora = new Date();

    // Obtém a data atual no formato AAAA-MM-DD.
    const hoje = agora.toLocaleDateString("en-CA");

    // Conta quantos pedidos possuem um dos status informados.
    const contar = (...status) =>
        pedidos.filter(p => status.includes(p.status)).length;

    // Monta os indicadores que serão apresentados no painel.
    const cartoes = [
        ["Pedidos hoje", pedidos.filter(p => p.data === hoje).length],
        ["Aguardando", contar("Aguardando confirmação", "Confirmado")],
        ["Em preparo", contar("Em preparo")],
        ["Prontos", contar("Pronto")]
    ];

    // Define os títulos das seções.
    $("tituloResumoPedidos").textContent = "Resumo dos Pedidos";
    $("tituloListaPedidos").textContent = "Pedidos";

    // Gera os cartões com os indicadores calculados.
    $("resumoPedidos").innerHTML = cartoes.map(([titulo, valor]) =>
        `<div class="dashboard-card"><h3>${titulo}</h3>
         <p class="dashboard-number">${valor}</p></div>`
    ).join("");

    // Oculta a opção de criar pedidos para o cozinheiro.
    if (cargo === "cozinheiro") {
        $("acaoNovoPedido").style.display = "none";
    }
}


// ============================================================
// EVENTOS DE PESQUISA E FILTROS
// ============================================================

// Atualiza a listagem enquanto o usuário digita.
$("buscarPedido").addEventListener("input", pesquisar);

// Atualiza a listagem quando o filtro de status é alterado.
$("filtroStatusPedido").addEventListener("change", pesquisar);

// Limpa os filtros e apresenta novamente todos os pedidos.
$("limparFiltrosPedido").addEventListener("click", () => {
    $("buscarPedido").value = "";
    $("filtroStatusPedido").value = "";
    pesquisar();
});


// ============================================================
// INICIALIZAÇÃO
// ============================================================

// Carrega os pedidos e monta a tela com os dados atualizados.
carregar();