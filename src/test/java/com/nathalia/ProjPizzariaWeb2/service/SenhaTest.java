
package com.nathalia.ProjPizzariaWeb2.service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class SenhaTest {

    // Verifica se a senha é armazenada de forma protegida
    // e se a senha original é aceita na conferência.
    @Test
    void senhaCorretaEAceita() {
        String salva = Senha.gerar("123456");
        assertNotEquals("123456", salva);
        assertTrue(Senha.conferir("123456", salva));

        // Exibe uma mensagem no console após as verificações.
        System.out.println("OK - Criptografia: a senha foi protegida e a senha correta foi aceita.");
    }

    // Verifica se uma senha incorreta é rejeitada pelo sistema.
    @Test
    void senhaErradaERecusada() {
        assertFalse(Senha.conferir("errada", Senha.gerar("123456")));

        // Exibe uma mensagem no console após a verificação.
        System.out.println("OK - Login: o sistema rejeitou a senha incorreta.");
    }
}