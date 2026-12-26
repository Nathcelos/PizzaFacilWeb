
// ============================================================
// RECUPERAÇÃO DOS DADOS DA SESSÃO
// ============================================================

// Recupera os dados do usuário armazenados no sessionStorage.
// Caso não exista uma sessão registrada, retorna null.
const sessaoUsuario = JSON.parse(
    sessionStorage.getItem("pizzaFacil_usuario") || "null"
);


// ============================================================
// PERMISSÕES DE ACESSO POR CARGO
// ============================================================

// Define quais páginas cada cargo pode acessar no sistema.
const permissoesPaginas = {
    gerente: ["inicio", "pedidos", "novo-pedido", "entregas", "clientes",
              "estoque", "cardapio", "funcionarios", "caixa", "relatorios"],
    atendente: ["inicio", "pedidos", "novo-pedido", "clientes", "cardapio", "caixa"],
    cozinheiro: ["inicio", "pedidos", "estoque"],
    entregador: ["inicio", "entregas"]
};


// ============================================================
// VALIDAÇÃO DE ACESSO À PÁGINA
// ============================================================

// Verifica se existe um usuário conectado.
if (!sessaoUsuario) {

    // Sem uma sessão registrada, redireciona para a página de login.
    window.location.href = "/";

} else {

    // --------------------------------------------------------
    // IDENTIFICAÇÃO DA PÁGINA SOLICITADA
    // --------------------------------------------------------

    // Obtém o nome da página atual a partir da URL.
    const paginaAtual = window.location.pathname.split("/").pop();

    // Recupera a lista de páginas permitidas para o cargo do usuário.
    // Caso o cargo não esteja cadastrado, utiliza uma lista vazia.
    const paginasPermitidas = permissoesPaginas[sessaoUsuario.cargo] || [];


    // --------------------------------------------------------
    // VERIFICAÇÃO DAS PERMISSÕES
    // --------------------------------------------------------

    // Verifica se a página atual está na lista de permissões.
    if (!paginasPermitidas.includes(paginaAtual)) {

        // Informa que o usuário não possui autorização para acessar.
        alert("Você não tem permissão para acessar esta página.");

        // Redireciona o usuário para a página inicial.
        window.location.href = "/inicio";
    }
}