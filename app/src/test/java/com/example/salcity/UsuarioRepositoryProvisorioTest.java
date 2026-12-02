package com.example.salcity;

import static org.junit.Assert.*;

import com.example.salcity.data.UsuarioRepository;
import com.example.salcity.data.UsuarioRepositoryProvisorio;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/**
 * Testa a classe REAL de cadastro do app (e não uma cópia da regra).
 * Casos: CT01 a CT05 no nível do repositório, e defeito D02.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {34})
public class UsuarioRepositoryProvisorioTest {

    private UsuarioRepositoryProvisorio repo;

    private static class Captura implements UsuarioRepository.CadastroCallback {
        Long id;
        String erro;
        @Override public void onSucesso(long id) { this.id = id; }
        @Override public void onErro(String mensagem) { this.erro = mensagem; }
    }

    @Before
    public void preparar() {
        repo = new UsuarioRepositoryProvisorio();
    }

    /** O repositório responde pela fila da thread principal: é preciso "soltá-la". */
    private Captura cadastrar(String nome, String email, String senha) {
        Captura c = new Captura();
        repo.cadastrar(nome, email, senha, c);
        ShadowLooper.idleMainLooper();
        return c;
    }

    @Test
    public void dadosValidos_cadastroComSucesso() {
        Captura c = cadastrar("Ana", "ana@email.com", "12345678");
        assertNull(c.erro);
        assertNotNull(c.id);
    }

    @Test
    public void nomeVazio_temErro() {
        assertEquals("Informe o nome.", cadastrar("   ", "ana@email.com", "12345678").erro);
        assertEquals("Informe o nome.", cadastrar(null, "ana@email.com", "12345678").erro);
    }

    @Test
    public void emailInvalido_temErro() {
        assertEquals("E-mail inválido.", cadastrar("Ana", "ana@", "12345678").erro);
        assertEquals("E-mail inválido.", cadastrar("Ana", "", "12345678").erro);
        assertEquals("E-mail inválido.", cadastrar("Ana", null, "12345678").erro);
    }

    @Test
    public void senhaComSeteCaracteres_eRejeitada_comOitoEAceita() {
        assertEquals("A senha deve ter pelo menos 8 caracteres.",
                cadastrar("Ana", "ana@email.com", "1234567").erro);
        assertNull(cadastrar("Ana", "ana@email.com", "12345678").erro);
    }

    @Test
    public void emailComEspacosEMaiusculas_eNormalizadoEAceito() {
        assertNull(cadastrar("Ana", "  ANA@Email.com  ", "12345678").erro);
    }

    // Teste de caracterização do defeito D02: não há persistência nem checagem de duplicidade.
    // Quando o cadastro real existir, este teste deve ser invertido (o 2º cadastro deve falhar).
    @Test
    public void defeitoD02_mesmoEmailEAceitoDuasVezes() {
        assertNull(cadastrar("Ana", "ana@email.com", "12345678").erro);
        assertNull(cadastrar("Ana", "ana@email.com", "12345678").erro);
    }
}
