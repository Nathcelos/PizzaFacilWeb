
// ============================================================
// ACESSO AOS ELEMENTOS HTML
// ============================================================

// Função auxiliar para localizar elementos pelo ID.
const $ = id => document.getElementById(id);

// Referências aos principais elementos da tela de produtos.
const formProduto = $("formProduto");
const categoriaProduto = $("categoriaProduto");
const listaProdutos = $("listaProdutos");
const pesquisaProduto = $("pesquisaProduto");
const filtroCategoria = $("filtroCategoria");
const botaoSalvar = $("botaoSalvarProduto");
const botaoCancelar = $("cancelarEdicaoProduto");


// ============================================================
// CONTROLE DE PERMISSÕES DO USUÁRIO
// ============================================================

// Recupera os dados do usuário armazenados na sessão.
const usuarioCardapio = JSON.parse(
    sessionStorage.getItem("pizzaFacil_usuario") || "null"
);

// Verifica se o usuário possui cargo de gerente.
const podeGerenciar = usuarioCardapio?.cargo === "gerente";


// ============================================================
// VARIÁVEIS DE CONTROLE
// ============================================================

// Armazena os produtos carregados da API.
let produtos = [];

// Guarda o código do produto que está sendo editado.
// Quando for null, significa que um novo produto será cadastrado.
let produtoEmEdicao = null;

// Esconde o formulário de cadastro e edição para usuários
// que não possuem permissão de gerenciamento.
if (!podeGerenciar) {
    formProduto.closest("section").hidden = true;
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

    // Exibe a mensagem retornada pela API em caso de erro.
    if (!resposta.ok) {
        alert(dados?.mensagem || "Erro ao acessar o servidor.");
        throw new Error("Erro " + resposta.status);
    }

    return dados;
}


// ============================================================
// CARREGAMENTO DOS PRODUTOS
// ============================================================

// Busca todos os produtos cadastrados no servidor
// e atualiza a listagem exibida na tela.
async function carregarProdutos() {
    produtos = await chamarApi("/api/produtos");
    pesquisarProdutos();
}


// ============================================================
// CAMPOS DE PREÇO CONFORME A CATEGORIA
// ============================================================

// Controla quais campos de preço aparecem e são obrigatórios
// conforme a categoria selecionada no formulário.
//
// Pizza: utiliza preços por tamanho (pequena, média e grande).
// Bebida e adicional: utilizam um único preço.
function atualizarCamposPreco() {
    const pizza = categoriaProduto.value === "pizza";
    const unico = ["bebida", "adicional"].includes(categoriaProduto.value);

    // Exibe apenas os campos de preço correspondentes à categoria.
    $("precosPizza").hidden = !pizza;
    $("precoUnico").hidden = !unico;

    // Define quais campos precisam ser preenchidos.
    ["precoPequena", "precoMedia", "precoGrande"]
        .forEach(id => $(id).required = pizza);
    $("precoProduto").required = unico;
}


// ============================================================
// FORMATAÇÃO DE PREÇOS E DISPONIBILIDADE
// ============================================================

// Converte um valor numérico para uma representação em reais.
// Retorna "-" quando o preço não estiver informado.
function reais(valor) {
    return valor == null ? "-" : "R$ " + Number(valor).toFixed(2);
}

// Monta o texto dos preços de acordo com a categoria do produto.
// Para pizzas, apresenta os preços por tamanho.
// Para as demais categorias, apresenta o preço único.
function textoPreco(p) {
    return p.categoria === "pizza"
        ? `P: ${reais(p.precoPequena)} | M: ${reais(p.precoMedia)} | G: ${reais(p.precoGrande)}`
        : reais(p.precoProduto);
}

// Converte o valor interno da disponibilidade
// para um texto mais amigável na interface.
function textoDisponibilidade(p) {
    return p.disponibilidade === "disponivel" ? "Disponível" : "Indisponível";
}


// ============================================================
// EXIBIÇÃO DA LISTA DE PRODUTOS
// ============================================================

// Monta a tabela de produtos com seus dados e botões de ação.
// Os botões de edição e exclusão aparecem somente para gerentes.
function mostrarProdutos(lista) {
    listaProdutos.innerHTML = "";

    // Exibe uma mensagem caso nenhum produto seja encontrado.
    if (lista.length === 0) {
        listaProdutos.innerHTML =
            '<tr><td colspan="6">Nenhum produto cadastrado.</td></tr>';
        return;
    }

    // Cria uma linha da tabela para cada produto.
    lista.forEach(produto => {
        const linha = document.createElement("tr");

        // Preenche as colunas com os dados do produto.
        [produto.codigo, produto.nome, produto.categoria,
         textoPreco(produto), textoDisponibilidade(produto)].forEach(dado => {
            const celula = document.createElement("td");
            celula.textContent = dado;
            linha.appendChild(celula);
        });

        // A visualização está disponível para todos os usuários.
        const acoes = [["Visualizar", visualizarProduto]];

        // Adiciona as ações de gerenciamento somente para gerentes.
        if (podeGerenciar) {
            acoes.push(["Editar", editarProduto], ["Excluir", excluirProduto]);
        }

        // Cria a coluna que contém os botões de ação.
        const celulaAcoes = document.createElement("td");

        acoes.forEach(([texto, funcao]) => {
            const botao = document.createElement("button");
            botao.type = "button";
            botao.textContent = texto;

            // Associa a ação ao produto correspondente.
            botao.addEventListener("click", () => funcao(produto));

            celulaAcoes.appendChild(botao);
        });

        linha.appendChild(celulaAcoes);
        listaProdutos.appendChild(linha);
    });
}


// ============================================================
// PESQUISA E FILTRO DE PRODUTOS
// ============================================================

// Filtra os produtos pelo nome e pela categoria selecionada.
// Os dois critérios podem ser utilizados simultaneamente.
function pesquisarProdutos() {
    const termo = pesquisaProduto.value.trim().toLowerCase();
    const categoria = filtroCategoria.value;

    mostrarProdutos(produtos.filter(p =>
        p.nome.toLowerCase().includes(termo) &&
        (!categoria || p.categoria === categoria)
    ));
}


// ============================================================
// VISUALIZAÇÃO DOS DADOS DO PRODUTO
// ============================================================

// Exibe os detalhes do produto selecionado em uma janela de alerta.
function visualizarProduto(p) {
    alert(
        "DADOS DO PRODUTO\n\n" +
        "Código: " + p.codigo + "\n" +
        "Nome: " + p.nome + "\n" +
        "Categoria: " + p.categoria + "\n" +
        "Descrição: " + (p.descricao || "Não informada") + "\n" +
        "Preço: " + textoPreco(p) + "\n" +
        "Disponibilidade: " + textoDisponibilidade(p)
    );
}


// ============================================================
// EDIÇÃO DE PRODUTOS
// ============================================================

// Preenche o formulário com os dados do produto selecionado.
// Também altera o texto do botão para indicar que o formulário
// está no modo de edição.
function editarProduto(p) {
    produtoEmEdicao = p.codigo;

    $("nomeProduto").value = p.nome;
    categoriaProduto.value = p.categoria;
    $("descricaoProduto").value = p.descricao || "";
    $("disponibilidadeProduto").value = p.disponibilidade;

    // Atualiza os campos de preço antes de preencher seus valores.
    atualizarCamposPreco();

    // Preenche os preços correspondentes ao produto selecionado.
    ["precoPequena", "precoMedia", "precoGrande", "precoProduto"]
        .forEach(campo => $(campo).value = p[campo] ?? "");

    botaoSalvar.textContent = "Salvar alterações";
    botaoCancelar.hidden = false;

    // Leva o usuário até o início da página, onde está o formulário.
    window.scrollTo({ top: 0, behavior: "smooth" });
}


// ============================================================
// EXCLUSÃO DE PRODUTOS
// ============================================================

// Solicita confirmação antes de excluir o produto.
// Após a exclusão, atualiza a listagem.
async function excluirProduto(p) {
    if (!confirm(`Deseja excluir o produto ${p.nome}?`)) return;

    await chamarApi("/api/produtos/" + p.codigo, "DELETE");
    await carregarProdutos();

    alert("Produto excluído com sucesso!");
}


// ============================================================
// LIMPEZA DO FORMULÁRIO
// ============================================================

// Limpa os campos e encerra o modo de edição.
// Restaura o texto original do botão de cadastro
// e oculta o botão de cancelamento.
function limparFormulario() {
    formProduto.reset();
    produtoEmEdicao = null;
    botaoSalvar.textContent = "Cadastrar Produto";
    botaoCancelar.hidden = true;

    // Reorganiza os campos de preço conforme a categoria atual.
    atualizarCamposPreco();
}


// ============================================================
// CADASTRO E ATUALIZAÇÃO DE PRODUTOS
// ============================================================

// Evento acionado ao enviar o formulário.
// Decide entre cadastrar um novo produto ou atualizar um existente.
formProduto.addEventListener("submit", async function (event) {
    event.preventDefault();

    // Converte os campos de preço para número.
    // Retorna null quando o campo estiver vazio.
    const numero = id => $(id).value ? Number($(id).value) : null;

    // Reúne os dados preenchidos no formulário.
    const dados = {
        nome: $("nomeProduto").value.trim(),
        categoria: categoriaProduto.value,
        descricao: $("descricaoProduto").value.trim(),
        disponibilidade: $("disponibilidadeProduto").value,
        precoPequena: numero("precoPequena"),
        precoMedia: numero("precoMedia"),
        precoGrande: numero("precoGrande"),
        precoProduto: numero("precoProduto")
    };

    // Se não houver produto em edição, realiza um novo cadastro.
    if (produtoEmEdicao === null) {
        await chamarApi("/api/produtos", "POST", dados);
        alert("Produto cadastrado com sucesso!");
    } else {
        // Caso contrário, atualiza o produto identificado pelo código.
        await chamarApi("/api/produtos/" + produtoEmEdicao, "PUT", dados);
        alert("Produto atualizado com sucesso!");
    }

    // Limpa o formulário e atualiza a listagem após a operação.
    limparFormulario();
    await carregarProdutos();
});


// ============================================================
// EVENTOS DOS CAMPOS E BOTÕES
// ============================================================

// Atualiza os campos de preço quando a categoria é alterada.
categoriaProduto.addEventListener("change", atualizarCamposPreco);

// Cancela a edição e limpa o formulário.
botaoCancelar.addEventListener("click", limparFormulario);

// Executa a pesquisa ao clicar no botão correspondente.
$("botaoPesquisarProduto").addEventListener("click", pesquisarProdutos);

// Atualiza os resultados enquanto o usuário digita.
pesquisaProduto.addEventListener("input", pesquisarProdutos);

// Atualiza os resultados quando a categoria do filtro é alterada.
filtroCategoria.addEventListener("change", pesquisarProdutos);

// Limpa os campos de pesquisa e remove o filtro de categoria.
$("limparPesquisaProduto").addEventListener("click", function () {
    pesquisaProduto.value = "";
    filtroCategoria.value = "";
    pesquisarProdutos();
});


// ============================================================
// INICIALIZAÇÃO
// ============================================================

// Configura inicialmente os campos de preço
// e carrega os produtos cadastrados no servidor.
atualizarCamposPreco();
carregarProdutos();
