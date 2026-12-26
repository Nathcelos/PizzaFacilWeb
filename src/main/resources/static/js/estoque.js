
// ============================================================
// ACESSO AOS ELEMENTOS HTML
// ============================================================

// Função auxiliar para localizar elementos pelo ID.
const $ = id => document.getElementById(id);

// Referências aos principais elementos da tela de estoque.
const formEstoque = $("formEstoque");
const listaEstoque = $("listaEstoque");


// ============================================================
// CONTROLE DE PERMISSÕES DO USUÁRIO
// ============================================================

// Recupera os dados do usuário armazenados na sessão.
const usuarioEstoque = JSON.parse(
    sessionStorage.getItem("pizzaFacil_usuario") || "null"
);

// Verifica se o usuário possui cargo de gerente.
const podeGerenciar = usuarioEstoque?.cargo === "gerente";


// ============================================================
// VARIÁVEIS DE CONTROLE
// ============================================================

// Armazena os itens de estoque carregados do servidor.
let itens = [];

// Guarda o ID do item que está sendo editado.
// Quando for null, significa que um novo item será cadastrado.
let itemEmEdicao = null;

// Oculta a seção de cadastro e edição para usuários
// que não possuem permissão de gerenciamento.
if (!podeGerenciar) {
    $("secaoCadastroEstoque").style.display = "none";
}


// ============================================================
// COMUNICAÇÃO COM A API
// ============================================================

// Função centralizada para realizar requisições ao servidor.
// Parâmetros:
// - url: endereço da API.
// - metodo: método HTTP (GET, POST, PUT, DELETE etc.).
// - corpo: dados enviados na requisição, quando necessário.
async function chamarApi(url, metodo = "GET", corpo) {
    const resposta = await fetch(url, {
        method: metodo,
        headers: { "Content-Type": "application/json" },
        body: corpo ? JSON.stringify(corpo) : undefined
    });

    // Converte a resposta do servidor para JSON.
    const texto = await resposta.text();
    const dados = texto ? JSON.parse(texto) : null;

    // Exibe uma mensagem caso a requisição apresente erro.
    if (!resposta.ok) {
        alert(dados?.mensagem || "Erro ao acessar o servidor.");
        throw new Error("Erro " + resposta.status);
    }

    return dados;
}


// ============================================================
// CARREGAMENTO DO ESTOQUE
// ============================================================

// Busca os itens cadastrados na API e atualiza a listagem
// conforme os filtros de pesquisa selecionados.
async function carregarEstoque() {
    itens = await chamarApi("/api/estoque");
    pesquisarEstoque();
}


// ============================================================
// VERIFICAÇÃO DE ESTOQUE BAIXO
// ============================================================

// Compara a quantidade atual do item com seu estoque mínimo.
// Retorna true quando a quantidade estiver igual ou abaixo
// do limite mínimo configurado.
function estoqueBaixo(item) {
    return Number(item.quantidade) <= Number(item.estoqueMinimo);
}


// ============================================================
// EXIBIÇÃO DA LISTA DE ESTOQUE
// ============================================================

// Monta a tabela com os dados dos itens cadastrados.
// Os botões de edição e exclusão aparecem somente para gerentes.
// A ação de ajuste fica disponível para todos os usuários.
function mostrarEstoque(lista) {
    listaEstoque.innerHTML = "";

    // Exibe uma mensagem caso nenhum item seja encontrado.
    if (lista.length === 0) {
        listaEstoque.innerHTML =
            '<tr><td colspan="9">Nenhum item encontrado.</td></tr>';
        return;
    }

    // Cria uma linha da tabela para cada item do estoque.
    lista.forEach(item => {
        const linha = document.createElement("tr");

        // Organiza os dados que serão apresentados nas colunas.
        [item.id, item.nome, item.categoria,
         `${item.quantidade} ${item.unidade}`,
         `${item.estoqueMinimo} ${item.unidade}`,
         item.fornecedor || "-", item.validade || "-",
         estoqueBaixo(item) ? "Estoque baixo" : "Normal"].forEach(dado => {
            const celula = document.createElement("td");
            celula.textContent = dado;
            linha.appendChild(celula);
        });

        // Define as ações disponíveis conforme a permissão do usuário.
        const acoes = podeGerenciar
            ? [["Editar", editarItem], ["Excluir", excluirItem]]
            : [];

        // O ajuste de quantidade fica disponível independentemente
        // do cargo do usuário.
        acoes.push(["Ajustar", ajustarItem]);

        // Cria a coluna de ações e seus respectivos botões.
        const celulaAcoes = document.createElement("td");

        acoes.forEach(([texto, funcao]) => {
            const botao = document.createElement("button");
            botao.type = "button";
            botao.textContent = texto;

            // Associa a ação ao item correspondente.
            botao.addEventListener("click", () => funcao(item));

            celulaAcoes.appendChild(botao);
        });

        linha.appendChild(celulaAcoes);
        listaEstoque.appendChild(linha);
    });
}


// ============================================================
// PESQUISA E FILTROS DO ESTOQUE
// ============================================================

// Filtra os itens pelo nome, categoria e situação do estoque.
// Os filtros podem ser utilizados simultaneamente.
function pesquisarEstoque() {
    const termo = $("buscarEstoque").value.trim().toLowerCase();
    const categoria = $("filtroCategoria").value;
    const situacao = $("filtroSituacao").value;

    mostrarEstoque(itens.filter(item =>
        item.nome.toLowerCase().includes(termo) &&
        (!categoria || item.categoria === categoria) &&
        (!situacao || (situacao === "baixo") === estoqueBaixo(item))
    ));
}


// ============================================================
// EDIÇÃO DE ITENS DO ESTOQUE
// ============================================================

// Preenche o formulário com os dados do item selecionado,
// permitindo alterar suas informações.
function editarItem(item) {
    // Ativa o modo de edição e guarda o ID do item.
    itemEmEdicao = item.id;

    // Preenche os campos do formulário com os dados existentes.
    $("nomeItem").value = item.nome;
    $("categoriaItem").value = item.categoria;
    $("quantidadeItem").value = item.quantidade;
    $("unidadeItem").value = item.unidade;
    $("estoqueMinimo").value = item.estoqueMinimo;
    $("fornecedorItem").value = item.fornecedor || "";
    $("validadeItem").value = item.validade || "";

    // Leva o usuário até o formulário de edição.
    formEstoque.scrollIntoView({ behavior: "smooth" });
}


// ============================================================
// EXCLUSÃO DE ITENS DO ESTOQUE
// ============================================================

// Solicita confirmação antes de excluir o item.
// Após a exclusão, atualiza a listagem.
async function excluirItem(item) {
    if (!confirm(`Deseja excluir o item ${item.nome}?`)) return;

    // Envia a solicitação de exclusão para a API.
    await chamarApi("/api/estoque/" + item.id, "DELETE");

    // Atualiza os dados exibidos na tela.
    await carregarEstoque();

    alert("Item excluído com sucesso!");
}


// ============================================================
// AJUSTE DE QUANTIDADE DO ESTOQUE
// ============================================================

// Permite informar uma nova quantidade total para o item,
// atualizar sua validade e registrar uma observação.
// Os dados são enviados para o endpoint específico de ajuste.
async function ajustarItem(item) {

    // Solicita a nova quantidade total do item.
    const quantidade = prompt(
        `${item.nome}\nQuantidade atual: ${item.quantidade} ${item.unidade}\n\n` +
        "Digite a nova quantidade total:"
    );

    // Interrompe o ajuste caso o usuário cancele.
    if (quantidade === null) return;

    // Verifica se a quantidade foi preenchida corretamente
    // e se não possui valor negativo.
    if (quantidade.trim() === "" || !(Number(quantidade) >= 0)) {
        alert("Digite uma quantidade válida, sem valores negativos.");
        return;
    }

    // Solicita uma nova validade.
    // Quando o campo ficar vazio, a validade não será alterada
    // conforme a regra definida no envio dos dados.
    const validade = prompt(
        "Nova validade (AAAA-MM-DD). Deixe em branco para manter:", ""
    );

    if (validade === null) return;

    // Solicita uma observação opcional sobre o ajuste realizado.
    const observacao = prompt("Observação do ajuste (opcional):", "");
    if (observacao === null) return;

    // Envia os dados do ajuste para a API.
    await chamarApi(`/api/estoque/${item.id}/ajuste`, "PUT", {
        quantidade: Number(quantidade),
        validade: validade.trim() || null,
        observacao: observacao.trim()
    });

    // Atualiza a tabela e informa a conclusão da operação.
    await carregarEstoque();
    alert("Estoque atualizado com sucesso!");
}


// ============================================================
// CADASTRO E ATUALIZAÇÃO DE ITENS
// ============================================================

// Evento acionado ao enviar o formulário.
// Decide entre cadastrar um novo item ou atualizar um existente.
formEstoque.addEventListener("submit", async function (event) {
    event.preventDefault();

    // Reúne os dados preenchidos no formulário.
    const dados = {
        nome: $("nomeItem").value.trim(),
        categoria: $("categoriaItem").value,
        quantidade: Number($("quantidadeItem").value),
        unidade: $("unidadeItem").value,
        estoqueMinimo: Number($("estoqueMinimo").value),
        fornecedor: $("fornecedorItem").value.trim(),
        validade: $("validadeItem").value || null
    };

    // Se não houver item em edição, realiza um novo cadastro.
    if (itemEmEdicao === null) {
        await chamarApi("/api/estoque", "POST", dados);
        alert("Item cadastrado com sucesso!");
    } else {
        // Caso contrário, atualiza o item identificado pelo ID.
        await chamarApi("/api/estoque/" + itemEmEdicao, "PUT", dados);
        alert("Item atualizado com sucesso!");
    }

    // Encerra o modo de edição, limpa o formulário
    // e atualiza a listagem do estoque.
    itemEmEdicao = null;
    formEstoque.reset();
    await carregarEstoque();
});


// ============================================================
// CONTROLE DO FORMULÁRIO
// ============================================================

// Quando o formulário é limpo ou reiniciado,
// encerra o modo de edição.
formEstoque.addEventListener("reset", () => itemEmEdicao = null);


// ============================================================
// EVENTOS DE PESQUISA E FILTROS
// ============================================================

// Atualiza a pesquisa enquanto o usuário digita.
$("buscarEstoque").addEventListener("input", pesquisarEstoque);

// Atualiza a listagem quando a categoria é alterada.
$("filtroCategoria").addEventListener("change", pesquisarEstoque);

// Atualiza a listagem quando a situação do estoque é alterada.
$("filtroSituacao").addEventListener("change", pesquisarEstoque);

// Limpa todos os filtros e volta a exibir os itens cadastrados.
$("limparPesquisaEstoque").addEventListener("click", function () {
    $("buscarEstoque").value = "";
    $("filtroCategoria").value = "";
    $("filtroSituacao").value = "";
    pesquisarEstoque();
});


// ============================================================
// INICIALIZAÇÃO
// ============================================================

// Carrega os itens cadastrados no servidor
// assim que o JavaScript é executado ao abrir a página.
carregarEstoque();
