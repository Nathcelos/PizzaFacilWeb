
// ============================================================
// ACESSO AOS ELEMENTOS HTML
// ============================================================

// Função auxiliar para localizar elementos pelo ID.
const $ = id => document.getElementById(id);


// ============================================================
// ESTADO DO CAIXA
// ============================================================

// Armazena as informações atuais do caixa.
// "aberto" indica se existe um caixa em funcionamento.
// "movimentacoes" guarda o histórico de entradas e saídas.
let caixa = { aberto: false, movimentacoes: [] };


// ============================================================
// COMUNICAÇÃO COM A API
// ============================================================

// Função centralizada para realizar requisições ao servidor.
// Parâmetros:
// - url: endereço da API.
// - metodo: método HTTP (GET, POST, etc.). Padrão: GET.
// - corpo: dados enviados no corpo da requisição, quando necessário.
async function chamarApi(url, metodo = "GET", corpo) {
    const resposta = await fetch(url, {
        method: metodo,
        headers: { "Content-Type": "application/json" },
        body: corpo ? JSON.stringify(corpo) : undefined
    });

    // Converte a resposta do servidor para JSON.
    const texto = await resposta.text();
    const dados = texto ? JSON.parse(texto) : null;

    // Exibe uma mensagem caso a requisição não tenha sido concluída.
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
// CARREGAMENTO E ATUALIZAÇÃO DO CAIXA
// ============================================================

// Busca os dados atuais do caixa na API e atualiza as informações
// exibidas na tela, incluindo valores, status e permissões dos campos.
async function carregar() {
    caixa = await chamarApi("/api/caixa");

    // Atualiza o resumo do caixa na interface.
    $("statusCaixa").textContent = caixa.aberto ? "Aberto" : "Fechado";
    $("nomeResponsavel").textContent = caixa.responsavel;
    $("resumoValorInicial").textContent = moeda(caixa.valorInicial);
    $("totalEntradas").textContent = moeda(caixa.totalEntradas);
    $("totalSaidas").textContent = moeda(caixa.totalSaidas);
    $("saldoAtual").textContent = moeda(caixa.saldo);

    // Habilita ou desabilita os campos conforme a situação do caixa.
    // Os campos de abertura ficam bloqueados quando o caixa está aberto.
    $("formAberturaCaixa").querySelectorAll("input, button")
        .forEach(campo => campo.disabled = caixa.aberto);

    // As movimentações só podem ser registradas com o caixa aberto.
    $("formMovimentacao").querySelectorAll("input, select, button")
        .forEach(campo => campo.disabled = !caixa.aberto);

    // O botão de fechamento só fica disponível com o caixa aberto.
    $("botaoFecharCaixa").disabled = !caixa.aberto;

    // Atualiza a tabela com o histórico de movimentações.
    mostrarHistorico();
}


// ============================================================
// HISTÓRICO DE MOVIMENTAÇÕES
// ============================================================

// Exibe as movimentações na tabela.
// Também realiza a filtragem pelo texto digitado no campo de busca.
function mostrarHistorico() {
    const termo = $("buscarMovimentacao").value.trim().toLowerCase();
    const corpo = $("listaMovimentacoes");

    // Filtra as movimentações pela descrição e inverte a ordem
    // para apresentar os registros mais recentes primeiro.
    const lista = caixa.movimentacoes
        .filter(m => m.descricao.toLowerCase().includes(termo))
        .reverse();

    // Limpa a tabela antes de inserir os registros atualizados.
    corpo.innerHTML = "";

    // Exibe uma mensagem quando não existem movimentações encontradas.
    if (lista.length === 0) {
        corpo.innerHTML =
            '<tr><td colspan="5">Nenhuma movimentação encontrada.</td></tr>';
        return;
    }

    // Cria uma linha da tabela para cada movimentação.
    lista.forEach(m => {
        const linha = document.createElement("tr");

        // Organiza os dados que serão apresentados em cada coluna.
        // A data é convertida do formato AAAA-MM-DD para DD/MM/AAAA.
        [m.data.split("-").reverse().join("/"), m.descricao,
         m.tipo === "entrada" ? "Entrada" : "Saída",
         m.pagamento, moeda(m.valor)].forEach(dado => {
            const celula = document.createElement("td");
            celula.textContent = dado;
            linha.appendChild(celula);
        });

        corpo.appendChild(linha);
    });
}


// ============================================================
// ABERTURA DO CAIXA
// ============================================================

// Evento acionado ao enviar o formulário de abertura do caixa.
$("formAberturaCaixa").addEventListener("submit", async function (event) {
    event.preventDefault();

    // Envia os dados do responsável e do valor inicial para a API.
    await chamarApi("/api/caixa/abrir", "POST", {
        responsavel: $("responsavelCaixa").value.trim(),
        valorInicial: Number($("valorInicial").value)
    });

    // Limpa o formulário, atualiza a tela e informa o sucesso.
    this.reset();
    await carregar();
    alert("Caixa aberto com sucesso!");
});


// ============================================================
// REGISTRO DE MOVIMENTAÇÕES
// ============================================================

// Evento acionado ao enviar o formulário de movimentação.
// Registra uma entrada ou saída no caixa.
$("formMovimentacao").addEventListener("submit", async function (event) {
    event.preventDefault();

    // Envia os dados da movimentação para a API.
    await chamarApi("/api/caixa/movimentacoes", "POST", {
        tipo: $("tipoMovimentacao").value,
        descricao: $("descricaoMovimentacao").value.trim(),
        pagamento: $("formaPagamento").value,
        valor: Number($("valorMovimentacao").value)
    });

    // Limpa o formulário e atualiza os valores e o histórico do caixa.
    this.reset();
    await carregar();
    alert("Movimentação registrada com sucesso!");
});


// ============================================================
// FECHAMENTO DO CAIXA
// ============================================================

// Evento acionado ao clicar no botão de fechamento.
// Solicita confirmação antes de enviar o fechamento para a API.
$("botaoFecharCaixa").addEventListener("click", async () => {
    if (!confirm("Fechar o caixa? Saldo: " + moeda(caixa.saldo))) return;

    // Solicita o fechamento do caixa ao servidor.
    await chamarApi("/api/caixa/fechar", "POST");

    // Atualiza a interface e informa que o caixa foi fechado.
    await carregar();
    alert("Caixa fechado com sucesso!");
});


// ============================================================
// BUSCA NO HISTÓRICO
// ============================================================

// Atualiza a tabela automaticamente enquanto o usuário digita.
$("buscarMovimentacao").addEventListener("input", mostrarHistorico);


// ============================================================
// INICIALIZAÇÃO
// ============================================================

// Ao carregar o JavaScript, busca os dados do caixa
// e prepara a interface com as informações do servidor.
carregar();
