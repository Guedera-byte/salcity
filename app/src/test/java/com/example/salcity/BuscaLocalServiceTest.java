package com.example.salcity;

import static org.junit.Assert.*;

import com.example.salcity.home.BuscaLocalService;
import com.example.salcity.model.CoordenadasSalvador;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * Testa a busca local da Home. Casos: CA08 e defeito D05.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {34})
public class BuscaLocalServiceTest {

    private final BuscaLocalService busca = new BuscaLocalService();

    @Test
    public void pelourinho_encontraIgnorandoMaiusculas() {
        assertEquals(CoordenadasSalvador.PELOURINHO, busca.buscar("Pelourinho"));
        assertEquals(CoordenadasSalvador.PELOURINHO, busca.buscar("PELOURINHO"));
    }

    @Test
    public void farolEBarra_apontamParaOFarolDaBarra() {
        assertEquals(CoordenadasSalvador.FAROL_BARRA, busca.buscar("farol"));
        assertEquals(CoordenadasSalvador.FAROL_BARRA, busca.buscar("praia da barra"));
    }

    @Test
    public void mercadoOuModelo_apontamParaOMercadoModelo() {
        assertEquals(CoordenadasSalvador.MERCADO_MODELO, busca.buscar("Mercado Modelo"));
        assertEquals(CoordenadasSalvador.MERCADO_MODELO, busca.buscar("modelo"));
    }

    @Test
    public void termoDesconhecido_devolveNulo() {
        assertNull(busca.buscar("xyz"));
    }

    // Teste de caracterização do defeito D05: o Elevador Lacerda e a Igreja do Bonfim
    // existem em CoordenadasSalvador, mas a busca não os reconhece.
    // Quando a busca usar a base de locais, este teste deve ser invertido.
    @Test
    public void defeitoD05_locaisConhecidosDoProjetoNaoSaoEncontrados() {
        assertNull(busca.buscar("Elevador Lacerda"));
        assertNull(busca.buscar("Igreja do Bonfim"));
    }
}
