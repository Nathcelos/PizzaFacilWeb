
// ============================================================
// ACESSO AOS ELEMENTOS HTML
// ============================================================

// Função auxiliar para localizar elementos pelo ID.
const $ = id => document.getElementById(id);


// ============================================================
// VARIÁVEIS DE CONTROLE
// ============================================================

// Armazena os pedidos que possuem a modalidade de entrega Delivery.
let entregas = [];


// ============================================================
// COMUNICAÇÃO COM A API
// ============================================================

// Função centralizada para realizar requisições ao servidor.
// Parâmetros:
// - url: endereço da API.
// - metodo: método HTTP (GET, POST, PUT etc.).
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
// FORMATAÇÃO DE VALORES
// ============================================================

// Converte um valor numérico para o formato de moeda brasileira (R$).
const moeda = valor => Number(valor || 0)
    .toLocaleString("pt-BR", { style: "currency", currency: "BRL" });


// ============================================================
// CARREGAMENTO DAS ENTREGAS
// ============================================================

// Busca os pedidos na API e mantém somente aqueles
// cuja modalidade de entrega seja Delivery.
async function carregar() {
    const pedidos = await chamarApi("/api/pedidos");
    entregas = pedidos.filter(p => p.entrega === "Delivery");

    // Função auxiliar para contar quantas entregas existem
    // em cada situação.
    const contar = status => entregas.filter(p => p.status === status).length;

    // Atualiza os indicadores de acompanhamento na tela.
    $("totalAguardando").textContent = contar("Pronto");
    $("totalAndamento").textContent = contar("Saiu para entrega");
    $("totalConcluidas").textContent = contar("Concluído");

    // Atualiza a tabela de entregas.
    mostrar();
}


// ============================================================
// ATUALIZAÇÃO DO STATUS DA ENTREGA
// ============================================================

// Solicita confirmação antes de alterar o status do pedido.
// Após a atualização na API, recarrega os dados da tela.
async function mudarStatus(p, status) {
    if (!confirm(`Pedido ${p.numero}: mudar para "${status}"?`)) return;

    // Envia o novo status para o servidor.
    await chamarApi(`/api/pedidos/${p.numero}/status`, "PUT", { status });

    // Atualiza os indicadores e a tabela após a alteração.
    await carregar();
}


// ============================================================
// EXIBIÇÃO E FILTRAGEM DAS ENTREGAS
// ============================================================

// Filtra e monta a tabela de entregas.
// Permite pesquisar pelo número do pedido ou nome do cliente,
// além de filtrar os registros pelo status.
function mostrar() {
    const termo = $("buscarEntrega").value.trim().toLowerCase();
    const filtro = $("filtroEntrega").value;

    // Aplica os filtros de pesquisa e status.
    const lista = entregas.filter(p =>
        (p.numero + " " + p.cliente).toLowerCase().includes(termo) &&
        (!filtro || p.status === filtro)
    );

    const corpo = $("listaEntregas");
    corpo.innerHTML = "";

    // Exibe uma mensagem caso nenhum pedido corresponda aos filtros.
    if (lista.length === 0) {
        corpo.innerHTML = '<tr><td colspan="7">Nenhuma entrega encontrada.</td></tr>';
        return;
    }

    // Cria uma linha da tabela para cada entrega encontrada.
    lista.forEach(p => {
        const linha = document.createElement("tr");

        // Monta o endereço completo do cliente.
        // O complemento só é acrescentado quando estiver preenchido.
        const endereco = `${p.endereco}, ${p.numeroEndereco} - ${p.bairro}` +
            (p.complemento ? ` (${p.complemento})` : "");

        // Organiza os dados que serão apresentados nas colunas.
        [p.numero, p.cliente, p.telefone, endereco,
         moeda(p.valor), p.status].forEach(dado => {
            const celula = document.createElement("td");
            celula.textContent = dado;
            linha.appendChild(celula);
        });


        // ----------------------------------------------------
        // BOTÕES DE AÇÃO CONFORME O STATUS
        // ----------------------------------------------------

        // Define a ação disponível de acordo com a situação atual
        // da entrega.
        const botao = document.createElement("button");
        botao.type = "button";

        if (p.status === "Pronto") {
            // Inicia o processo de entrega.
            botao.textContent = "Iniciar entrega";
            botao.onclick = () => mudarStatus(p, "Saiu para entrega");
        } else if (p.status === "Saiu para entrega") {
            // Finaliza a entrega do pedido.
            botao.textContent = "Finalizar entrega";
            botao.onclick = () => mudarStatus(p, "Concluído");
        } else {
            // Para pedidos em outros status, exibe a situação atual
            // e desabilita o botão.
            botao.textContent = p.status;
            botao.disabled = true;
        }

        // Adiciona o botão à última coluna da tabela.
        const celula = document.createElement("td");
        celula.appendChild(botao);
        linha.appendChild(celula);
        corpo.appendChild(linha);
    });
}


// ============================================================
// EVENTOS DE PESQUISA E FILTROS
// ============================================================

// Atualiza a tabela enquanto o usuário digita o termo de pesquisa.
$("buscarEntrega").addEventListener("input", mostrar);

// Atualiza a tabela quando o status selecionado no filtro é alterado.
$("filtroEntrega").addEventListener("change", mostrar);

// Limpa os filtros e volta a exibir todas as entregas.
$("limparFiltrosEntrega").addEventListener("click", () => {
    $("buscarEntrega").value = "";
    $("filtroEntrega").value = "";
    mostrar();
});


// ============================================================
// INICIALIZAÇÃO
// ============================================================

// Busca os pedidos do servidor e carrega as entregas na tela
// assim que o JavaScript é executado.
carregar();
