
// ============================================================
// ACESSO AO FORMULÁRIO DE LOGIN
// ============================================================

// Localiza o formulário de login pelo ID.
const formLogin = document.getElementById("formLogin");


// ============================================================
// AUTENTICAÇÃO DO USUÁRIO
// ============================================================

// Executa o processo de login quando o formulário é enviado.
formLogin.addEventListener("submit", async function (event) {
    // Impede o envio tradicional do formulário.
    event.preventDefault();

    // Elemento responsável por exibir mensagens de erro.
    const mensagemErro = document.getElementById("mensagemErro");


    // --------------------------------------------------------
    // ENVIO DAS CREDENCIAIS PARA A API
    // --------------------------------------------------------

    // Envia usuário e senha para o endpoint de autenticação.
    const resposta = await fetch("/api/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            // Remove espaços desnecessários antes e depois do usuário.
            usuario: document.getElementById("usuario").value.trim(),

            // Envia a senha sem modificar seu conteúdo.
            senha: document.getElementById("senha").value
        })
    });

    // Converte a resposta do servidor para JSON.
    const dados = await resposta.json();


    // --------------------------------------------------------
    // TRATAMENTO DE ERROS DE AUTENTICAÇÃO
    // --------------------------------------------------------

    // Se a API retornar uma resposta de erro, exibe a mensagem
    // recebida ou uma mensagem padrão e interrompe o processo.
    if (!resposta.ok) {
        mensagemErro.textContent = dados.mensagem || "Erro ao entrar.";
        return;
    }


    // --------------------------------------------------------
    // ARMAZENAMENTO DA SESSÃO E REDIRECIONAMENTO
    // --------------------------------------------------------

    // Armazena os dados retornados pela API na sessão do navegador.
    sessionStorage.setItem("pizzaFacil_usuario", JSON.stringify(dados));

    // Redireciona o usuário para a página inicial do sistema.
    window.location.href = "/inicio";
});