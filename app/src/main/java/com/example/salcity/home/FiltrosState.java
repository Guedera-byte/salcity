package com.example.salcity.home;

import android.content.Intent;
import com.example.salcity.model.HomeConfig;
import java.util.ArrayList;

/**
 * Estado dos filtros recebidos da tela de filtros (serão aplicados com os dados do back-end).
 * Responsabilidade única: guardar e atualizar os filtros ativos.
 */
public class FiltrosState {
    public static final String REGIAO_PADRAO = "Toda Salvador";

    private ArrayList<String> temasAtivos = new ArrayList<>();
    private String regiaoAtiva = REGIAO_PADRAO;
    private String transporteAtivo = null;
    private int orcamentoMin = HomeConfig.ORCAMENTO_MIN_PADRAO;
    private int orcamentoMax = HomeConfig.ORCAMENTO_MAX_PADRAO;

    /** Atualiza o estado a partir do Intent devolvido pela FiltrosActivity. */
    public void atualizarDe(Intent dados) {
        ArrayList<String> temas = dados.getStringArrayListExtra("temas");
        temasAtivos = temas == null ? new ArrayList<>() : temas;
        regiaoAtiva = dados.getStringExtra("localizacao");
        if (regiaoAtiva == null) regiaoAtiva = REGIAO_PADRAO;
        transporteAtivo = dados.getStringExtra("transporte");
        orcamentoMin = dados.getIntExtra("orcamento_min", HomeConfig.ORCAMENTO_MIN_PADRAO);
        orcamentoMax = dados.getIntExtra("orcamento_max", HomeConfig.ORCAMENTO_MAX_PADRAO);
    }

    public ArrayList<String> getTemasAtivos() { return temasAtivos; }
    public String getRegiaoAtiva() { return regiaoAtiva; }
    public String getTransporteAtivo() { return transporteAtivo; }
    public int getOrcamentoMin() { return orcamentoMin; }
    public int getOrcamentoMax() { return orcamentoMax; }
}
