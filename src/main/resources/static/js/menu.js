
// ============================================================
// ACESSO AO MENU E DADOS DO USUÁRIO
// ============================================================

// Localiza o elemento onde o menu será carregado.
const menu = document.getElementById("menu");

// Recupera os dados do usuário armazenados na sessão.
// Caso não exista usuário salvo, retorna null.
const usuarioLogado = JSON.parse(
    sessionStorage.getItem("pizzaFacil_usuario") || "null"
);


// ============================================================
// PERMISSÕES DE ACESSO POR CARGO
// ============================================================

// Define quais páginas cada tipo de usuário pode visualizar
// no menu de navegação.
const permissoes = {
    gerente: ["inicio", "pedidos", "novo-pedido", "entregas", "clientes",
              "estoque", "cardapio", "funcionarios", "caixa", "relatorios"],
    atendente: ["inicio", "pedidos", "novo-pedido", "clientes", "cardapio", "caixa"],
    cozinheiro: ["inicio", "pedidos", "estoque"],
    entregador: ["inicio", "entregas"]
};


// ============================================================
// CARREGAMENTO E CONFIGURAÇÃO DO MENU
// ============================================================

// Busca o conteúdo do menu no servidor e aplica as permissões
// correspondentes ao cargo do usuário conectado.
async function carregarMenu() {

    // Solicita ao back-end o HTML do menu.
    const resposta = await fetch("/menu");

    // Interrompe o carregamento caso o servidor retorne erro.
    if (!resposta.ok) {
        console.error("Erro ao carregar o menu:", resposta.status);
        return;
    }

    // Insere o HTML recebido dentro do elemento do menu.
    menu.innerHTML = await resposta.text();


    // --------------------------------------------------------
    // IDENTIFICAÇÃO DO CARGO E DA PÁGINA ATUAL
    // --------------------------------------------------------

    // Obtém o cargo do usuário conectado.
    const cargo = usuarioLogado.cargo;

    // Identifica a página atual pela última parte da URL.
    const paginaAtual = window.location.pathname.split("/").pop();


    // --------------------------------------------------------
    // CONTROLE DE VISIBILIDADE DOS LINKS
    // --------------------------------------------------------

    // Percorre todos os links de navegação do menu.
    menu.querySelectorAll("nav a").forEach(link => {

        // Obtém o nome da página a partir do endereço do link.
        const pagina = link.getAttribute("href").split("/").pop();

        // Remove do menu os links que não são permitidos
        // para o cargo do usuário.
        if (!permissoes[cargo].includes(pagina)) {
            link.parentElement.remove();

        // Destaca o link correspondente à página atual.
        } else if (pagina === paginaAtual) {
            link.classList.add("ativo");
        }
    });


    // --------------------------------------------------------
    // EXIBIÇÃO DOS DADOS DO USUÁRIO
    // --------------------------------------------------------

    // Localiza a área da logo no menu.
    const logo = menu.querySelector(".logo");

    if (logo) {
        // Cria um elemento para identificar o usuário conectado.
        const nome = document.createElement("p");
        nome.className = "usuario-menu";

        // Exibe o nome e o cargo do usuário.
        nome.textContent = `${usuarioLogado.nome} (${cargo})`;

        // Adiciona a identificação abaixo da logo.
        logo.appendChild(nome);
    }


    // --------------------------------------------------------
    // EVENTO DE SAÍDA DO SISTEMA
    // --------------------------------------------------------

    // Localiza o link responsável pelo logout.
    const sair = menu.querySelector(".logout a");

    if (sair) {
        // Remove os dados do usuário da sessão ao clicar em sair.
        sair.addEventListener("click", () => {
            sessionStorage.removeItem("pizzaFacil_usuario");
        });
    }
}


// ============================================================
// INICIALIZAÇÃO
// ============================================================

// Carrega o menu somente quando existe um usuário conectado
// e o elemento HTML destinado ao menu está disponível.
if (usuarioLogado && menu) {
    carregarMenu();
}