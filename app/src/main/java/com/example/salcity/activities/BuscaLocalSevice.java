package com.example.salcity.home;

import com.example.salcity.model.CoordenadasSalvador;
import com.example.salcity.model.HomeConfig;
import com.google.android.gms.maps.model.LatLng;
import java.util.Locale;

/**
 * Busca demonstrativa por nome: converte o texto digitado em uma coordenada.
 * Não depende de Activity nem de mapa, então pode ser testada com JUnit puro.
 */
public class BuscaLocalService {

    /**
     * @param busca texto digitado pelo usuário.
     * @return coordenada do local reconhecido, ou null se nenhum termo for reconhecido.
     */
    public LatLng buscar(String busca) {
        String termo = busca.toLowerCase(Locale.ROOT);
        if (termo.contains(HomeConfig.TERMO_PELOURINHO)) return CoordenadasSalvador.PELOURINHO;
        if (termo.contains(HomeConfig.TERMO_FAROL) || termo.contains(HomeConfig.TERMO_BARRA)) return CoordenadasSalvador.FAROL_BARRA;
        if (termo.contains(HomeConfig.TERMO_MERCADO) || termo.contains(HomeConfig.TERMO_MODELO)) return CoordenadasSalvador.MERCADO_MODELO;
        return null;
    }
}
