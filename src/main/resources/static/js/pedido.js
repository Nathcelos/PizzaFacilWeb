
// ============================================================
// ACESSO AOS ELEMENTOS HTML
// ============================================================

// Função auxiliar para localizar elementos pelo ID.
const $ = id => document.getElementById(id);

// Referências aos elementos principais do formulário.
const formPedido = $("formPedido");
const tipoPizza = $("tipoPizza");
const tipoEntrega = $("tipoEntrega");
const listaItens = $("listaItensPedido");

// Verifica se existe um número de pedido na URL para edição.
const numeroEdicao = new URLSearchParams(window.location.search).get("editar");

// Relaciona cada tamanho de pizza ao campo de preço correspondente.
const tamanhos = { pequena: "precoPequena", media: "precoMedia", grande: "precoGrande" };


// ============================================================
// VARIÁVEIS DE CONTROLE
// ============================================================

// Armazena os produtos e clientes carregados da API.
let produtos = [];
let clientes = [];

// Guarda os produtos adicionados ao pedido atual.
let itensPedido = [];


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
// FORMATAÇÃO E BUSCA DE PRODUTOS
// ============================================================

// Converte um valor numérico para o formato de moeda brasileira (R$).
const moeda = valor => Number(valor || 0)
    .toLocaleString("pt-BR", { style: "currency", currency: "BRL" });

// Localiza um produto pelo nome na lista carregada da API.
const buscarProduto = nome => produtos.find(p => p.nome === nome);


// ============================================================
// PREENCHIMENTO DAS LISTAS DE PRODUTOS
// ============================================================

// Preenche um campo de seleção com produtos de determinada categoria.
// Apenas produtos disponíveis são exibidos.
function preencherLista(select, categoria) {
    select.length = 1; // mantém só a opção "Selecione"

    produtos
        .filter(p => p.categoria === categoria && p.disponibilidade === "disponivel")
        .forEach(p => select.add(new Option(p.nome, p.nome)));
}


// ============================================================
// SELEÇÃO E SUGESTÃO DE CLIENTES
// ============================================================

// Cria uma lista de sugestões com os clientes cadastrados.
// Ao selecionar um cliente, seu telefone é preenchido automaticamente.
function prepararClientes() {
    const sugestoes = document.createElement("datalist");
    sugestoes.id = "sugestoesClientes";

    clientes.forEach(c => sugestoes.appendChild(new Option(c.telefone, c.nome)));

    document.body.appendChild(sugestoes);
    $("cliente").setAttribute("list", sugestoes.id);

    // Atualiza o telefone quando um cliente cadastrado é identificado.
    $("cliente").addEventListener("input", () => {
        const cliente = clienteSelecionado();
        if (cliente) $("telefone").value = cliente.telefone;
    });
}


// Localiza o cliente selecionado pelo nome informado no formulário.
// A comparação ignora diferenças entre letras maiúsculas e minúsculas.
function clienteSelecionado() {
    const nome = $("cliente").value.trim().toLowerCase();
    return clientes.find(c => c.nome.toLowerCase() === nome);
}


// ============================================================
// ADIÇÃO DE ITENS AO PEDIDO
// ============================================================

// Adiciona uma pizza, bebida ou adicional à lista do pedido.
// Para pizzas com dois sabores, utiliza o maior preço entre eles.
function adicionarItem(tipo, produto, tamanho, quantidade, segundo) {

    // Impede a inclusão de quantidades inválidas.
    if (!Number.isInteger(quantidade) || quantidade < 1) {
        alert("Informe uma quantidade válida!");
        return;
    }

    // Identifica o campo de preço conforme o tipo de produto.
    const campoPreco = tipo === "pizza" ? tamanhos[tamanho] : "precoProduto";

    // Em pizzas de dois sabores, considera o maior preço.
    const preco = Math.max(produto[campoPreco], segundo ? segundo[campoPreco] : 0);

    // Monta o nome do item, incluindo o segundo sabor quando existir.
    let nome = produto.nome + (segundo ? " / " + segundo.nome : "");
    if (tipo === "pizza") nome = `Pizza ${tamanho}: ${nome}`;

    // Registra os dados do item na lista do pedido.
    itensPedido.push({
        tipo, nome, quantidade, preco,
        total: preco * quantidade,
        produtoId: produto.codigo,
        segundoSaborId: segundo ? segundo.codigo : null,
        tamanho: tipo === "pizza" ? tamanho : "unico"
    });

    // Atualiza a exibição dos itens e os valores do pedido.
    mostrarItens();
}


// ============================================================
// EXIBIÇÃO DOS ITENS DO PEDIDO
// ============================================================

// Monta a lista visual dos produtos adicionados ao pedido,
// criando também um botão para remover cada item.
function mostrarItens() {
    listaItens.innerHTML = "";

    // Exibe uma mensagem quando ainda não existem itens.
    if (itensPedido.length === 0) {
        listaItens.innerHTML = "<p>Nenhum produto adicionado.</p>";
    }

    itensPedido.forEach((item, indice) => {
        const linha = document.createElement("p");

        // Exibe nome, quantidade e valor total do item.
        linha.textContent = `${item.nome} — ${item.quantidade}x — ${moeda(item.total)} `;

        // Cria o botão responsável por remover o item.
        const botao = document.createElement("button");
        botao.type = "button";
        botao.textContent = "Remover";

        // Remove o item selecionado e atualiza a lista.
        botao.addEventListener("click", () => {
            itensPedido.splice(indice, 1);
            mostrarItens();
        });

        linha.appendChild(botao);
        listaItens.appendChild(linha);
    });

    // Atualiza os valores apresentados no resumo do pedido.
    atualizarResumo();
}


// ============================================================
// CÁLCULO DO RESUMO DO PEDIDO
// ============================================================

// Calcula subtotal, taxa de entrega e valor total.
// A taxa de R$ 7,00 é aplicada somente para pedidos delivery.
function atualizarResumo() {
    const subtotal = itensPedido.reduce((soma, item) => soma + Number(item.total), 0);
    const taxa = tipoEntrega.value === "delivery" ? 7 : 0;

    // Atualiza os valores na página.
    $("subtotal").textContent = moeda(subtotal);
    $("taxaEntrega").textContent = moeda(taxa);
    $("totalPedido").textContent = moeda(subtotal + taxa);
}


// ============================================================
// ATUALIZAÇÃO DOS CAMPOS DO FORMULÁRIO
// ============================================================

// Controla a exibição dos campos de segundo sabor e endereço,
// conforme as opções selecionadas pelo usuário.
function atualizarCampos() {

    // Verifica se a pizza será de dois sabores.
    const meio = tipoPizza.value === "meio";

    $("campoSegundoSabor").hidden = !meio;
    $("segundoSabor").disabled = !meio;

    // Verifica se o pedido será entregue no endereço do cliente.
    const delivery = tipoEntrega.value === "delivery";

    $("camposEndereco").hidden = !delivery;

    // Endereço, número e bairro são obrigatórios somente no delivery.
    ["endereco", "numero", "bairro"].forEach(id => $(id).required = delivery);

    // Atualiza o resumo conforme o tipo de entrega.
    atualizarResumo();
}


// ============================================================
// EVENTO: ADICIONAR PIZZA
// ============================================================

// Captura as informações da pizza selecionada e adiciona ao pedido.
$("adicionarPizza").addEventListener("click", () => {
    const sabor = buscarProduto($("saborPizza").value);
    const meio = tipoPizza.value === "meio";
    const segundo = meio ? buscarProduto($("segundoSabor").value) : null;
    const tamanho = $("tamanhoPizza").value;

    // Verifica se os sabores e o tamanho foram selecionados.
    if (!sabor || !tamanho || (meio && !segundo)) {
        alert("Selecione o sabor e o tamanho da pizza!");
        return;
    }

    // Impede a seleção do mesmo sabor nas duas metades.
    if (segundo && segundo.codigo === sabor.codigo) {
        alert("Escolha dois sabores diferentes.");
        return;
    }

    // Adiciona a pizza com a quantidade informada.
    adicionarItem("pizza", sabor, tamanho, Number($("quantidadePizza").value), segundo);
});


// ============================================================
// EVENTO: ADICIONAR BEBIDA
// ============================================================

// Captura a bebida selecionada e adiciona ao pedido.
$("adicionarBebida").addEventListener("click", () => {
    const bebida = buscarProduto($("bebida").value);

    // Exige a seleção de uma bebida antes de adicionar.
    if (!bebida) {
        alert("Selecione uma bebida!");
        return;
    }

    adicionarItem("bebida", bebida, "unico", Number($("quantidadeBebida").value));
});


// ============================================================
// EVENTO: ADICIONAR ADICIONAIS
// ============================================================

// Percorre os adicionais marcados e adiciona cada um ao pedido.
// Após a inclusão, desmarca a opção correspondente.
$("adicionarAdicionais").addEventListener("click", () => {
    document.querySelectorAll('input[name="adicionais"]:checked').forEach(caixa => {
        const adicional = buscarProduto(caixa.value);

        if (adicional) adicionarItem("adicional", adicional, "unico", 1);

        caixa.checked = false;
    });
});


// ============================================================
// EVENTOS DE ALTERAÇÃO DOS CAMPOS
// ============================================================

// Atualiza os campos e valores quando o tipo de pizza muda.
tipoPizza.addEventListener("change", atualizarCampos);

// Atualiza os campos de endereço e a taxa quando o tipo de entrega muda.
tipoEntrega.addEventListener("change", atualizarCampos);


// ============================================================
// EVENTO: LIMPAR FORMULÁRIO
// ============================================================

// Após o reset, limpa os itens do pedido e atualiza a interface.
// O setTimeout permite que o navegador conclua primeiro o reset.
formPedido.addEventListener("reset", () => setTimeout(() => {
    itensPedido = [];
    atualizarCampos();
    mostrarItens();
}, 0));


// ============================================================
// CADASTRO E ATUALIZAÇÃO DO PEDIDO
// ============================================================

// Trata o envio do formulário para cadastrar um novo pedido
// ou atualizar um pedido que já existe.
formPedido.addEventListener("submit", async event => {
    event.preventDefault();

    // Localiza o cliente correspondente ao nome informado.
    const cliente = clienteSelecionado();

    // Exige que o cliente esteja previamente cadastrado.
    if (!cliente) {
        alert("Escolha um cliente cadastrado. Se for novo, cadastre em Clientes.");
        return;
    }

    // Impede o envio de pedidos sem produtos.
    if (itensPedido.length === 0) {
        alert("Adicione pelo menos um produto ao pedido!");
        return;
    }

    // Verifica o tipo de entrega selecionado.
    const delivery = tipoEntrega.value === "delivery";

    // Retorna o valor de um campo de endereço somente para delivery.
    const texto = id => delivery ? $(id).value.trim() : "";


    // --------------------------------------------------------
    // MONTAGEM DOS DADOS DO PEDIDO
    // --------------------------------------------------------

    // Organiza as informações que serão enviadas para a API.
    const dados = {
        clienteId: cliente.id,
        entrega: delivery ? "Delivery" : "Retirada",
        endereco: texto("endereco"),
        numero: texto("numero"),
        bairro: texto("bairro"),
        complemento: texto("complemento"),
        pagamento: $("formaPagamento").value,
        observacoes: $("observacoes").value.trim(),
        itens: itensPedido
    };


    // --------------------------------------------------------
    // ENVIO PARA A API
    // --------------------------------------------------------

    // Se existir um número de edição, atualiza o pedido.
    // Caso contrário, realiza o cadastro de um novo pedido.
    const pedido = numeroEdicao
        ? await chamarApi("/api/pedidos/" + numeroEdicao, "PUT", dados)
        : await chamarApi("/api/pedidos", "POST", dados);


    // --------------------------------------------------------
    // FINALIZAÇÃO DO CADASTRO OU EDIÇÃO
    // --------------------------------------------------------

    // Informa o número do pedido salvo e seu valor total.
    alert(`Pedido ${pedido.numero} salvo!\nTotal: ${moeda(pedido.valor)}`);

    // Redireciona para a listagem de pedidos.
    window.location.href = "pedidos";
});


// ============================================================
// INICIALIZAÇÃO DO FORMULÁRIO
// ============================================================

// Carrega os produtos e clientes e prepara a tela.
// Também verifica se existe um pedido para edição.
async function iniciar() {

    // Busca os produtos e clientes cadastrados.
    produtos = await chamarApi("/api/produtos");
    clientes = await chamarApi("/api/clientes");

    // Preenche as opções de sabores e bebidas disponíveis.
    preencherLista($("saborPizza"), "pizza");
    preencherLista($("segundoSabor"), "pizza");
    preencherLista($("bebida"), "bebida");

    // Configura as sugestões de clientes no campo de seleção.
    prepararClientes();


    // --------------------------------------------------------
    // CARREGAMENTO DE PEDIDO PARA EDIÇÃO
    // --------------------------------------------------------

    // Se houver um número de pedido na URL, busca seus dados
    // e preenche o formulário para permitir a alteração.
    if (numeroEdicao) {
        const p = await chamarApi("/api/pedidos/" + numeroEdicao);

        // Atualiza os títulos e botões para indicar o modo de edição.
        $("tituloFormularioPedido").textContent = "Editar Pedido";
        $("botaoFinalizarPedido").textContent = "Salvar Alterações";
        $("cancelarEdicao").hidden = false;

        // Preenche os dados do cliente e do pagamento.
        $("cliente").value = p.cliente;
        $("telefone").value = p.telefone;
        $("formaPagamento").value = p.pagamento;
        $("observacoes").value = p.observacoes || "";

        // Restaura o tipo de entrega e os dados do endereço.
        tipoEntrega.value = p.entrega === "Delivery" ? "delivery" : "retirada";
        $("endereco").value = p.endereco || "";
        $("numero").value = p.numeroEndereco || "";
        $("bairro").value = p.bairro || "";
        $("complemento").value = p.complemento || "";

        // Recupera os itens que já pertencem ao pedido.
        itensPedido = p.itens;
    }


    // --------------------------------------------------------
    // ATUALIZAÇÃO FINAL DA INTERFACE
    // --------------------------------------------------------

    // Ajusta os campos conforme os valores carregados.
    atualizarCampos();

    // Exibe os itens e atualiza o resumo do pedido.
    mostrarItens();
}


// ============================================================
// EXECUÇÃO INICIAL
// ============================================================

// Inicia o carregamento dos dados e a preparação do formulário.
iniciar();