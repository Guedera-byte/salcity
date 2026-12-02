package com.example.salcity;

import static org.junit.Assert.*;

import com.example.salcity.data.AutenticacaoRepository;
import com.example.salcity.data.AutenticacaoRepositoryProvisorio;
import com.example.salcity.data.UsuarioLogado;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/**
 * Testa o login provisório real do app. Casos: CT06 e CT17 (defeito D01).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {34})
public class AutenticacaoRepositoryProvisorioTest {

    private AutenticacaoRepositoryProvisorio repo;

    private static class Captura implements AutenticacaoRepository.LoginCallback {
        UsuarioLogado usuario;
        String erro;
        @Override public void onSucesso(UsuarioLogado u) { usuario = u; }
        @Override public void onErro(String mensagem) { erro = mensagem; }
    }

    @Before
    public void preparar() {
        repo = new AutenticacaoRepositoryProvisorio();
    }

    private Captura entrar(String email, String senha) {
        Captura c = new Captura();
        repo.entrar(email, senha, c);
        ShadowLooper.idleMainLooper();
        return c;
    }

    // ---------- CT06: campos vazios não entram
    @Test
    public void emailVazio_temErro() {
        Captura c = entrar("", "12345678");
        assertEquals("Informe e-mail e senha.", c.erro);
        assertNull(c.usuario);
    }

    @Test
    public void senhaVazia_temErro() {
        Captura c = entrar("ana@email.com", "");
        assertEquals("Informe e-mail e senha.", c.erro);
        assertNull(c.usuario);
    }

    @Test
    public void camposNulos_temErro() {
        assertEquals("Informe e-mail e senha.", entrar(null, null).erro);
    }

    @Test
    public void emailSoComEspacos_temErro() {
        assertEquals("Informe e-mail e senha.", entrar("   ", "12345678").erro);
    }

    // ---------- CT17 / defeito D01 (teste de caracterização)
    // O COMPORTAMENTO CORRETO seria negar o acesso a uma senha errada.
    // Hoje qualquer senha preenchida é aceita. Quando o login real existir,
    // este teste deve ser invertido (assertNotNull(c.erro)).
    @Test
    public void defeitoD01_qualquerSenhaPreenchidaEAceita() {
        Captura certa = entrar("ana@email.com", "senhaCorreta1");
        Captura errada = entrar("ana@email.com", "qualquercoisa");
        assertNull(certa.erro);
        assertNull(errada.erro);
        assertNotNull(errada.usuario);
        assertEquals("ana@email.com", errada.usuario.email);
    }
}
