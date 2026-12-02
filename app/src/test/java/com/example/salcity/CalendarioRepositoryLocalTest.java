package com.example.salcity;

import static org.junit.Assert.*;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import com.example.salcity.data.CalendarioRepository;
import com.example.salcity.data.CalendarioRepositoryLocal;
import com.example.salcity.data.ItemCalendario;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;
import java.util.Set;

/**
 * Testes de unidade do CalendarioRepositoryLocal (classe real do app).
 * Casos: CT09, CT10, CT11, CT12, CT13, CT15, CT16 (e D03, D04).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {34})
public class CalendarioRepositoryLocalTest {

    private static final String PREFS_ROTEIROS = "salcity_roteiros_criados_demo";
    private static final String CHAVE_ROTEIROS = "roteiros_json";
    private static final String PREFS_FAVORITOS = "salcity_calendario_favoritos";

    private Context ctx;
    private CalendarioRepositoryLocal repo;

    /** Os callbacks do repositório são síncronos: basta guardar o valor. */
    private static class Captura<T> implements CalendarioRepository.Callback<T> {
        T valor;
        String erro;
        @Override public void onResultado(T resultado) { valor = resultado; }
        @Override public void onErro(String mensagem) { erro = mensagem; }
    }

    @Before
    public void preparar() {
        ctx = ApplicationProvider.getApplicationContext();
        ctx.getSharedPreferences(PREFS_ROTEIROS, Context.MODE_PRIVATE).edit().clear().commit();
        ctx.getSharedPreferences(PREFS_FAVORITOS, Context.MODE_PRIVATE).edit().clear().commit();
        repo = new CalendarioRepositoryLocal(ctx);
    }

    private static String roteiro(String id, String inicio, String fim) {
        return "{\"id\":\"" + id + "\",\"nome\":\"Roteiro " + id + "\","
                + "\"inicio\":\"" + inicio + "\",\"fim\":\"" + fim + "\"}";
    }

    private void salvar(String... roteiros) {
        String json = "[" + String.join(",", roteiros) + "]";
        ctx.getSharedPreferences(PREFS_ROTEIROS, Context.MODE_PRIVATE)
                .edit().putString(CHAVE_ROTEIROS, json).commit();
    }

    private List<ItemCalendario> doDia(int ano, int mes, int dia) {
        Captura<List<ItemCalendario>> c = new Captura<>();
        repo.listarDoDia(ano, mes, dia, c);
        assertNull(c.erro);
        return c.valor;
    }

    // ---------- CT09: aparece em todos os dias do período, inclusive nas fronteiras
    @Test
    public void roteiroAparece_noPrimeiroNoMeioENoUltimoDia() {
        salvar(roteiro("r1", "10/11/2026", "12/11/2026"));
        assertEquals(1, doDia(2026, 11, 10).size());
        assertEquals(1, doDia(2026, 11, 11).size());
        assertEquals(1, doDia(2026, 11, 12).size());
    }

    // ---------- CT10: não aparece fora do período
    @Test
    public void roteiroNaoAparece_umDiaAntesOuUmDiaDepois() {
        salvar(roteiro("r1", "10/11/2026", "12/11/2026"));
        assertTrue(doDia(2026, 11, 9).isEmpty());
        assertTrue(doDia(2026, 11, 13).isEmpty());
    }

    // ---------- CT13 (e CT07 no nível do repositório): períodos inválidos
    @Test
    public void periodoInvertido_nuncaAparece() {
        salvar(roteiro("r1", "12/11/2026", "10/11/2026")); // fim antes do início
        for (int dia = 9; dia <= 13; dia++) {
            assertTrue("dia " + dia, doDia(2026, 11, dia).isEmpty());
        }
    }

    @Test
    public void periodoDeUmDiaSo_inicioIgualAoFim_apareceNaqueleDia() {
        salvar(roteiro("r1", "10/11/2026", "10/11/2026"));
        assertEquals(1, doDia(2026, 11, 10).size());
        assertTrue(doDia(2026, 11, 11).isEmpty());
    }

    // ---------- CT12: formatos inválidos são ignorados (ramos de chaveDeTexto)
    @Test
    public void datasEmFormatoInvalido_saoIgnoradas() {
        salvar(roteiro("a", "2026-11-10", "2026-11-12"),   // formato errado
               roteiro("b", "10/13/2026", "12/13/2026"),   // mês 13
               roteiro("c", "32/01/2026", "33/01/2026"),   // dia 32
               roteiro("d", "abc", "def"));                // texto qualquer
        for (int dia = 1; dia <= 31; dia++) {
            assertTrue(doDia(2026, 11, dia).isEmpty());
            assertTrue(doDia(2026, 1, dia).isEmpty());
        }
    }

    // ---------- CT12 / defeito D03: dia inexistente (31/02) não deveria ser aceito
    // ESTE TESTE FALHA ENQUANTO O D03 NÃO FOR CORRIGIDO.
    // Roteiro de 28/02 a 31/02 (data que não existe) deve ser tratado como inválido.
    @Test
    public void dataInexistente_31DeFevereiro_naoEAceita() {
        salvar(roteiro("r1", "28/02/2026", "31/02/2026"));
        assertTrue(doDia(2026, 2, 28).isEmpty());
    }

    // ---------- CT15: JSON corrompido não derruba o app
    @Test
    public void jsonCorrompido_naoQuebra_eSoRestamOsEventosDemonstrativos() {
        ctx.getSharedPreferences(PREFS_ROTEIROS, Context.MODE_PRIVATE)
                .edit().putString(CHAVE_ROTEIROS, "{{lixo").commit();
        Captura<List<ItemCalendario>> c = new Captura<>();
        repo.listarTodos(c);
        assertNull(c.erro);
        assertEquals(3, c.valor.size());
        for (ItemCalendario item : c.valor) {
            assertEquals(ItemCalendario.Tipo.EVENTO, item.tipo);
        }
    }

    // ---------- CT16: dias do mês, inclusive ano bissexto
    @Test
    public void diasComItens_fevereiroTem28DiasEm2027E29EmAnoBissexto2028() {
        salvar(roteiro("r1", "01/01/2027", "31/12/2028"));

        Captura<Set<Integer>> c27 = new Captura<>();
        repo.diasComItens(2027, 2, c27);
        assertEquals(28, c27.valor.size());
        assertFalse(c27.valor.contains(29));

        Captura<Set<Integer>> c28 = new Captura<>();
        repo.diasComItens(2028, 2, c28);
        assertEquals(29, c28.valor.size());
        assertTrue(c28.valor.contains(29));
    }

    // ---------- CT11: alternar favorito duas vezes volta ao estado original
    @Test
    public void alternarFavorito_duasVezes_voltaAoEstadoOriginal() {
        salvar(roteiro("r1", "10/11/2026", "12/11/2026"));
        String chave = "roteiro_r1";

        Captura<Boolean> primeiro = new Captura<>();
        repo.alternarFavorito(chave, primeiro);
        assertTrue(primeiro.valor);

        Captura<List<ItemCalendario>> favoritos = new Captura<>();
        repo.listarFavoritos(favoritos);
        assertEquals(1, favoritos.valor.size());
        assertEquals(chave, favoritos.valor.get(0).chave);

        Captura<Boolean> segundo = new Captura<>();
        repo.alternarFavorito(chave, segundo);
        assertFalse(segundo.valor);

        Captura<List<ItemCalendario>> aposDesfazer = new Captura<>();
        repo.listarFavoritos(aposDesfazer);
        assertTrue(aposDesfazer.valor.isEmpty());
    }

    // ---------- D04 (teste de caracterização): eventos são fictícios e só existem em 31/10/2026
    @Test
    public void defeitoD04_eventosDemonstrativosSoExistemEm31DeOutubroDe2026() {
        List<ItemCalendario> dia31 = doDia(2026, 10, 31);
        assertEquals(3, dia31.size());
        assertTrue(doDia(2026, 11, 1).isEmpty());
        assertTrue(doDia(2027, 10, 31).isEmpty());
    }
}
