
// ============================================================
// ACESSO AOS ELEMENTOS HTML
// ============================================================

// Referências aos elementos utilizados na tela de clientes.
const formCliente = document.getElementById("formCliente");
const listaClientes = document.getElementById("listaClientes");

const pesquisaCliente = document.getElementById("pesquisaCliente");
const botaoPesquisar = document.getElementById("botaoPesquisarCliente");
const botaoLimparPesquisa = document.getElementById("limparPesquisaCliente");

const botaoSalvar = document.getElementById("botaoSalvarCliente");
const botaoCancelar = document.getElementById("cancelarEdicao");


// ============================================================
// VARIÁVEIS DE CONTROLE
// ============================================================

// Armazena os clientes carregados do servidor.
let clientes = [];

// Guarda o código do cliente que está sendo editado.
// Quando for null, significa que um novo cliente será cadastrado.
let clienteEmEdicao = null;


// ============================================================
// COMUNICAÇÃO COM O BACK-END
// ============================================================

// Função centralizada para realizar requisições à API.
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
// CARREGAMENTO DOS CLIENTES
// ============================================================

// Busca os clientes cadastrados na API.
// Também adapta o campo "id" recebido do servidor para "codigo",
// utilizado pelo restante deste JavaScript.
async function carregarClientes() {
    const lista = await chamarApi("/api/clientes");
    clientes = lista.map(c => ({ ...c, codigo: c.id }));
    mostrarClientes();
}


// ============================================================
// FUNÇÕES AUXILIARES DE VALIDAÇÃO
// ============================================================

// Remove todos os caracteres que não sejam números.
// Utilizada principalmente na validação e comparação de CPF,
// telefone e CEP.
function somenteNumeros(valor) {
    return String(valor || "").replace(/\D/g, "");
}

// Padroniza um texto para facilitar comparações.
// Remove espaços nas extremidades, converte para minúsculas
// e remove acentos.
function normalizarTexto(valor) {
    return String(valor || "")
        .trim()
        .toLowerCase()
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "");
}


// ============================================================
// VALIDAÇÃO DE CPF
// ============================================================

// Verifica se o CPF possui 11 dígitos e calcula seus dois
// dígitos verificadores para identificar números inválidos.
function validarCPF(cpf) {
    cpf = somenteNumeros(cpf);

    // Rejeita CPFs com quantidade incorreta de dígitos
    // ou formados por um único número repetido.
    if (cpf.length !== 11 || /^(\d)\1{10}$/.test(cpf)) {
        return false;
    }

    // Calcula e confere os dois dígitos verificadores do CPF.
    for (let tamanho = 9; tamanho <= 10; tamanho++) {
        let soma = 0;

        for (let i = 0; i < tamanho; i++) {
            soma += Number(cpf[i]) * (tamanho + 1 - i);
        }

        const digito = ((soma * 10) % 11) % 10;

        if (digito !== Number(cpf[tamanho])) {
            return false;
        }
    }

    return true;
}


// ============================================================
// VALIDAÇÃO DE TELEFONE
// ============================================================

// Verifica se o telefone possui 10 ou 11 dígitos,
// considerando o DDD e o número informado.
function validarTelefone(telefone) {
    const numero = somenteNumeros(telefone);
    return numero.length === 10 || numero.length === 11;
}


// ============================================================
// VALIDAÇÃO DE E-MAIL
// ============================================================

// Verifica se o e-mail possui um formato básico válido.
// Permite que o campo fique vazio, pois ele é opcional.
function validarEmail(email) {
    return !email || /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
}


// ============================================================
// EXIBIÇÃO DA TABELA DE CLIENTES
// ============================================================

// Monta a tabela com os dados dos clientes.
// Caso nenhum cliente seja encontrado, apresenta uma mensagem.
function mostrarClientes(lista = clientes) {
    listaClientes.innerHTML = "";

    if (lista.length === 0) {
        listaClientes.innerHTML =
            '<tr><td colspan="7">Nenhum cliente encontrado.</td></tr>';
        return;
    }

    // Cria uma linha da tabela para cada cliente.
    lista.forEach(cliente => {
        const linha = document.createElement("tr");

        // Monta o endereço utilizando rua, número e bairro.
        // Campos vazios são ignorados.
        const endereco = [cliente.rua, cliente.numero, cliente.bairro]
            .filter(Boolean)
            .join(", ");

        // Organiza os dados que serão apresentados nas colunas.
        const dados = [
            cliente.codigo,
            cliente.nome,
            cliente.cpf,
            cliente.telefone,
            cliente.email || "Não informado",
            endereco || "Não informado"
        ];

        dados.forEach(dado => {
            const celula = document.createElement("td");
            celula.textContent = dado;
            linha.appendChild(celula);
        });

        // Cria a coluna de ações disponíveis para cada cliente.
        const celulaAcoes = document.createElement("td");

        // Define as ações de visualização, edição e exclusão.
        const acoes = [
            ["Visualizar", visualizarCliente],
            ["Editar", editarCliente],
            ["Excluir", excluirCliente]
        ];

        // Cria os botões e associa cada um à sua respectiva função.
        acoes.forEach(([texto, funcao]) => {
            const botao = document.createElement("button");
            botao.type = "button";
            botao.textContent = texto;
            botao.addEventListener("click", () => funcao(cliente.codigo));
            celulaAcoes.appendChild(botao);
        });

        linha.appendChild(celulaAcoes);
        listaClientes.appendChild(linha);
    });
}


// ============================================================
// PESQUISA DE CLIENTES
// ============================================================

// Pesquisa clientes pelo nome, CPF ou telefone.
// A pesquisa por nome ignora diferenças entre letras maiúsculas,
// minúsculas e acentos. CPF e telefone são comparados apenas
// pelos seus caracteres numéricos.
function pesquisarClientes() {
    const termo = normalizarTexto(pesquisaCliente.value);
    const numeros = somenteNumeros(termo);

    mostrarClientes(clientes.filter(cliente =>
        normalizarTexto(cliente.nome).includes(termo) ||
        (numeros && somenteNumeros(cliente.cpf).includes(numeros)) ||
        (numeros && somenteNumeros(cliente.telefone).includes(numeros))
    ));
}

// Executa a pesquisa ao clicar no botão correspondente.
botaoPesquisar.addEventListener("click", pesquisarClientes);

// Atualiza os resultados enquanto o usuário digita.
pesquisaCliente.addEventListener("input", pesquisarClientes);

// Limpa o campo de pesquisa e volta a exibir todos os clientes.
botaoLimparPesquisa.addEventListener("click", function () {
    pesquisaCliente.value = "";
    mostrarClientes();
});


// ============================================================
// CADASTRO E ATUALIZAÇÃO DE CLIENTES
// ============================================================

// Evento acionado ao enviar o formulário.
// Realiza as validações dos dados e decide entre cadastrar
// um novo cliente ou atualizar um cliente existente.
formCliente.addEventListener("submit", async function (event) {
    event.preventDefault();

    // Função auxiliar para recuperar os valores dos campos
    // removendo espaços em branco das extremidades.
    const campo = id => document.getElementById(id).value.trim();

    // Reúne os dados preenchidos no formulário.
    const dadosCliente = {
        nome: campo("nomeCliente"),
        cpf: campo("cpfCliente"),
        telefone: campo("telefoneCliente"),
        email: campo("emailCliente"),
        cep: campo("cepCliente"),
        rua: campo("ruaCliente"),
        numero: campo("numeroCliente"),
        bairro: campo("bairroCliente"),
        complemento: campo("complementoCliente")
    };


    // --------------------------------------------------------
    // VALIDAÇÕES DOS DADOS INFORMADOS
    // --------------------------------------------------------

    // Verifica se o nome possui pelo menos 3 caracteres.
    if (dadosCliente.nome.length < 3) {
        alert("O nome deve ter pelo menos 3 caracteres.");
        return;
    }

    // Verifica se o CPF informado é válido.
    if (!validarCPF(dadosCliente.cpf)) {
        alert("CPF inválido. Verifique os números digitados.");
        return;
    }

    // Verifica se o telefone possui DDD e número.
    if (!validarTelefone(dadosCliente.telefone)) {
        alert("Telefone inválido. Informe DDD e número.");
        return;
    }

    // Verifica o formato do e-mail, quando informado.
    if (!validarEmail(dadosCliente.email)) {
        alert("Informe um endereço de e-mail válido.");
        return;
    }

    // Verifica se o CEP possui exatamente 8 dígitos,
    // caso o campo tenha sido preenchido.
    if (dadosCliente.cep && somenteNumeros(dadosCliente.cep).length !== 8) {
        alert("CEP inválido. Informe os 8 números.");
        return;
    }

    // Verifica se já existe outro cliente cadastrado com o mesmo CPF.
    // O cliente atualmente em edição é desconsiderado nessa comparação.
    const cpfDuplicado = clientes.some(cliente =>
        somenteNumeros(cliente.cpf) === somenteNumeros(dadosCliente.cpf) &&
        cliente.codigo !== clienteEmEdicao
    );

    if (cpfDuplicado) {
        alert("Já existe um cliente cadastrado com esse CPF.");
        return;
    }


    // --------------------------------------------------------
    // ENVIO DOS DADOS PARA A API
    // --------------------------------------------------------

    // Se houver um cliente em edição, realiza a atualização.
    if (clienteEmEdicao !== null) {
        await chamarApi("/api/clientes/" + clienteEmEdicao, "PUT", dadosCliente);
        alert("Cliente atualizado com sucesso!");
    } else {
        // Caso contrário, realiza um novo cadastro.
        await chamarApi("/api/clientes", "POST", dadosCliente);
        alert("Cliente cadastrado com sucesso!");
    }

    // Limpa o formulário, encerra a edição e atualiza a tabela.
    formCliente.reset();
    finalizarEdicao();
    pesquisaCliente.value = "";
    await carregarClientes();
});


// ============================================================
// VISUALIZAÇÃO DOS DADOS DO CLIENTE
// ============================================================

// Localiza o cliente pelo código e apresenta seus dados
// em uma janela de alerta.
function visualizarCliente(codigo) {
    const cliente = clientes.find(c => c.codigo === codigo);

    // Interrompe a execução caso o cliente não seja encontrado.
    if (!cliente) return;

    alert(
        "DADOS DO CLIENTE\n\n" +
        "Código: " + cliente.codigo + "\n" +
        "Nome: " + cliente.nome + "\n" +
        "CPF: " + cliente.cpf + "\n" +
        "Telefone: " + cliente.telefone + "\n" +
        "E-mail: " + (cliente.email || "Não informado") + "\n" +
        "CEP: " + (cliente.cep || "Não informado") + "\n" +
        "Rua: " + (cliente.rua || "Não informado") + "\n" +
        "Número: " + (cliente.numero || "Não informado") + "\n" +
        "Bairro: " + (cliente.bairro || "Não informado") + "\n" +
        "Complemento: " + (cliente.complemento || "Não informado")
    );
}


// ============================================================
// EDIÇÃO DE CLIENTES
// ============================================================

// Localiza o cliente pelo código e preenche o formulário
// com os dados existentes para permitir sua alteração.
function editarCliente(codigo) {
    const cliente = clientes.find(c => c.codigo === codigo);

    if (!cliente) return;

    // Ativa o modo de edição e guarda o código do cliente.
    clienteEmEdicao = codigo;

    // Preenche automaticamente os campos do formulário.
    ["nome", "cpf", "telefone", "email", "cep",
     "rua", "numero", "bairro", "complemento"].forEach(nome => {
        document.getElementById(nome + "Cliente").value = cliente[nome] || "";
    });

    // Altera o botão principal e exibe a opção de cancelar edição.
    botaoSalvar.textContent = "Salvar alterações";
    botaoCancelar.hidden = false;

    // Leva o usuário até o formulário no início da página.
    window.scrollTo({ top: 0, behavior: "smooth" });
}


// ============================================================
// EXCLUSÃO DE CLIENTES
// ============================================================

// Localiza o cliente e solicita confirmação antes de excluí-lo.
// Após a exclusão, atualiza a listagem.
async function excluirCliente(codigo) {
    const cliente = clientes.find(c => c.codigo === codigo);

    if (!cliente) return;

    // Solicita confirmação antes de executar a exclusão.
    if (!confirm(`Tem certeza que deseja excluir o cliente ${cliente.nome}?`)) {
        return;
    }

    // Envia a solicitação de exclusão para a API.
    await chamarApi("/api/clientes/" + codigo, "DELETE");

    // Caso o cliente excluído estivesse em edição,
    // limpa o formulário e encerra o modo de edição.
    if (clienteEmEdicao === codigo) {
        formCliente.reset();
        finalizarEdicao();
    }

    await carregarClientes();
    alert("Cliente excluído com sucesso!");
}


// ============================================================
// FINALIZAÇÃO DO MODO DE EDIÇÃO
// ============================================================

// Restaura o formulário para o modo de cadastro.
// Remove o código do cliente em edição, restaura o texto
// do botão principal e oculta o botão de cancelamento.
function finalizarEdicao() {
    clienteEmEdicao = null;
    botaoSalvar.textContent = "Cadastrar Cliente";
    botaoCancelar.hidden = true;
}


// ============================================================
// CANCELAMENTO DA EDIÇÃO
// ============================================================

// Limpa os campos do formulário e encerra a edição
// quando o usuário clica no botão de cancelar.
botaoCancelar.addEventListener("click", function () {
    formCliente.reset();
    finalizarEdicao();
});


// ============================================================
// INICIALIZAÇÃO
// ============================================================

// Carrega os clientes cadastrados no servidor
// assim que o JavaScript é executado ao abrir a página.
carregarClientes();
