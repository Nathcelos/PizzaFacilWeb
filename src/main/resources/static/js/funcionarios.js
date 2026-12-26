
// ============================================================
// ACESSO AOS ELEMENTOS HTML
// ============================================================

// Função auxiliar para localizar elementos pelo ID.
const $ = id => document.getElementById(id);

// Formulário e tabela de funcionários.
const formFuncionario = $("formFuncionario");
const listaFuncionarios = $("listaFuncionarios");

// Campos utilizados no cadastro e na edição.
const campos = ["nome", "cpf", "telefone", "email",
                "cargo", "usuario", "senha", "status"];

// Localiza um campo do formulário pelo nome.
const campo = nome => $(nome + "Funcionario");


// ============================================================
// VARIÁVEIS DE CONTROLE
// ============================================================

// Armazena os funcionários carregados da API.
let funcionarios = [];

// Guarda o código do funcionário que está sendo editado.
// Quando null, o formulário está em modo de cadastro.
let emEdicao = null;


// ============================================================
// COMUNICAÇÃO COM A API / BACK-END
// ============================================================

// Executa requisições HTTP e trata a resposta do servidor.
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
// CARREGAMENTO DOS FUNCIONÁRIOS
// ============================================================

// Busca todos os funcionários cadastrados e atualiza a listagem.
async function carregar() {
    funcionarios = await chamarApi("/api/funcionarios");
    pesquisar();
}


// ============================================================
// EXIBIÇÃO DOS FUNCIONÁRIOS NA TABELA
// ============================================================

// Monta as linhas da tabela com os dados recebidos.
function mostrar(lista) {
    listaFuncionarios.innerHTML = "";

    // Exibe uma mensagem quando nenhum funcionário é encontrado.
    if (lista.length === 0) {
        listaFuncionarios.innerHTML =
            '<tr><td colspan="9">Nenhum funcionário encontrado.</td></tr>';
        return;
    }

    lista.forEach(f => {
        const linha = document.createElement("tr");

        // Preenche as colunas com os dados do funcionário.
        // O status é convertido para uma descrição mais amigável.
        [f.codigo, f.nome, f.cpf, f.telefone, f.email, f.cargo, f.usuario,
         f.status === "ativo" ? "Ativo" : "Inativo"].forEach(dado => {
            const celula = document.createElement("td");
            celula.textContent = dado;
            linha.appendChild(celula);
        });

        // Cria a coluna com as ações disponíveis para o funcionário.
        const celulaAcoes = document.createElement("td");

        // Adiciona os botões de edição e alteração de status.
        [["Editar", editar],
         [f.status === "ativo" ? "Desativar" : "Ativar", alternarStatus]]
            .forEach(([texto, funcao]) => {
                const botao = document.createElement("button");
                botao.type = "button";
                botao.textContent = texto;

                // Associa a ação ao funcionário correspondente.
                botao.addEventListener("click", () => funcao(f));

                celulaAcoes.appendChild(botao);
            });

        linha.appendChild(celulaAcoes);
        listaFuncionarios.appendChild(linha);
    });
}


// ============================================================
// PESQUISA E FILTRO DE FUNCIONÁRIOS
// ============================================================

// Filtra a lista pelo nome, CPF, usuário e cargo selecionado.
function pesquisar() {
    const termo = $("buscarFuncionario").value.trim().toLowerCase();
    const cargo = $("filtroCargo").value;

    mostrar(funcionarios.filter(f =>
        (f.nome + " " + f.cpf + " " + f.usuario).toLowerCase().includes(termo) &&
        (!cargo || f.cargo === cargo)
    ));
}


// ============================================================
// EDIÇÃO DE FUNCIONÁRIO
// ============================================================

// Preenche o formulário com os dados do funcionário selecionado.
function editar(f) {
    emEdicao = f.codigo;

    // Copia os valores do funcionário para os campos correspondentes.
    campos.forEach(nome => campo(nome).value = f[nome] || "");

    // A senha deixa de ser obrigatória durante a edição.
    campo("senha").required = false;
    campo("senha").placeholder = "Deixe vazio para manter";

    // Atualiza os textos e a visibilidade dos controles do formulário.
    $("botaoSalvarFuncionario").textContent = "Salvar alterações";
    $("cancelarEdicaoFuncionario").hidden = false;
    $("tituloFormulario").textContent = "Editar funcionário";

    // Leva o formulário até a área visível da página.
    formFuncionario.scrollIntoView({ behavior: "smooth" });
}


// ============================================================
// LIMPEZA DO FORMULÁRIO
// ============================================================

// Restaura o formulário para o modo de cadastro.
function limpar() {
    formFuncionario.reset();
    emEdicao = null;

    // Restaura a obrigatoriedade e a aparência do campo de senha.
    campo("senha").required = true;
    campo("senha").placeholder = "";

    // Restaura os textos e oculta o botão de cancelar edição.
    $("botaoSalvarFuncionario").textContent = "Cadastrar funcionário";
    $("cancelarEdicaoFuncionario").hidden = true;
    $("tituloFormulario").textContent = "Cadastrar funcionário";
}


// ============================================================
// ATIVAÇÃO E DESATIVAÇÃO DE FUNCIONÁRIOS
// ============================================================

// Alterna o status do funcionário entre ativo e inativo.
async function alternarStatus(f) {
    // Solicita confirmação antes de alterar a situação.
    if (!confirm(`Alterar a situação de ${f.nome}?`)) return;

    // Envia a solicitação de alteração para a API.
    await chamarApi(`/api/funcionarios/${f.codigo}/status`, "PUT");

    // Atualiza a tabela após a alteração.
    await carregar();
}


// ============================================================
// CADASTRO E ATUALIZAÇÃO DE FUNCIONÁRIOS
// ============================================================

// Trata o envio do formulário.
formFuncionario.addEventListener("submit", async function (event) {
    event.preventDefault();

    // Reúne os valores dos campos para enviar à API.
    const dados = {};
    campos.forEach(nome => dados[nome] = campo(nome).value.trim());

    // Se não houver funcionário em edição, realiza um novo cadastro.
    if (emEdicao === null) {
        await chamarApi("/api/funcionarios", "POST", dados);
        alert("Funcionário cadastrado com sucesso!");
    } else {
        // Caso contrário, atualiza o funcionário selecionado.
        await chamarApi("/api/funcionarios/" + emEdicao, "PUT", dados);
        alert("Funcionário atualizado com sucesso!");
    }

    // Limpa o formulário e atualiza a listagem.
    limpar();
    await carregar();
});


// ============================================================
// EVENTOS DOS BOTÕES E FILTROS
// ============================================================

// Cancela a edição e restaura o formulário.
$("cancelarEdicaoFuncionario").addEventListener("click", limpar);

// Limpa os campos do formulário.
$("limparFormularioFuncionario").addEventListener("click", limpar);

// Atualiza a pesquisa enquanto o usuário digita.
$("buscarFuncionario").addEventListener("input", pesquisar);

// Atualiza a listagem quando o cargo selecionado muda.
$("filtroCargo").addEventListener("change", pesquisar);

// Limpa os filtros e exibe novamente todos os funcionários.
$("limparFiltrosFuncionario").addEventListener("click", function () {
    $("buscarFuncionario").value = "";
    $("filtroCargo").value = "";
    pesquisar();
});


// ============================================================
// INICIALIZAÇÃO
// ============================================================

// Carrega os funcionários assim que o script é executado.
carregar();
