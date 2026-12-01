package com.example.salcity.activities;

/*
 * =============================================================
 * SALCITY | HOME ACTIVITY | JAVA | VERSÃO DOCUMENTADA
 * =============================================================
 * Arquivo: app/src/main/java/com/example/salcity/activities/HomeActivity.java
 * Finalidade: controlar a Home desenhada em activity_home.xml.
 *
 * RESPONSABILIDADE (após refatoração): porta de entrada da Home.
 * Liga os botões às telas e DELEGA o restante:
 *  - Google Maps e localização ........ home/MapaController
 *  - Places + pop-up de detalhes ...... home/DetalhesLocalSheet
 *  - Busca demonstrativa por nome ..... home/BuscaLocalService
 *  - Filtros recebidos ................ home/FiltrosState
 *  - Constantes e coordenadas ......... model/HomeConfig, model/CoordenadasSalvador
 *
 * IMPORTANTE: não altera autenticação nem bibliotecas do colega.
 * Requer: ConfirmacaoSaida.java, Activities já existentes,
 * logo_salcity.png, layouts e drawables fornecidos neste ZIP,
 * e res/layout/bottom_sheet_local.xml.
 * O mapa requer MAPS_API_KEY válida, Maps SDK for Android e
 * Places API (New) ativas para a mesma chave.
 * =============================================================
 */

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.example.salcity.R;
import com.example.salcity.home.BuscaLocalService;
import com.example.salcity.home.DetalhesLocalSheet;
import com.example.salcity.home.FiltrosState;
import com.example.salcity.home.MapaController;
import com.google.android.gms.maps.model.LatLng;
import android.Manifest;

/** Home SalCity: interface e navegação. Sem dependência de serviços do back-end. */
public class HomeActivity extends AppCompatActivity {
    // Campo de busca visual da Home (pesquisa local de demonstração).
    private EditText campoPesquisaHome;

    private final FiltrosState filtros = new FiltrosState();
    private final BuscaLocalService buscaLocal = new BuscaLocalService();
    private MapaController mapa;
    private DetalhesLocalSheet detalhesLocal;

    // Recebe o resultado sem recriar a Home nem abrir a tela de roteiros.
    private final ActivityResultLauncher<Intent> resultadoFiltros =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), resultado -> {
                if (resultado.getResultCode() != Activity.RESULT_OK || resultado.getData() == null) return;
                filtros.atualizarDe(resultado.getData());
                Toast.makeText(this,
                        "Filtros salvos. Serão aplicados com os dados do back-end.",
                        Toast.LENGTH_SHORT).show();
            });

    // Solicita a permissão somente quando o usuário toca em "Minha localização".
    private final ActivityResultLauncher<String> permissaoLocalizacao =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedida -> {
                if (concedida) mapa.ativarMinhaLocalizacao();
                else Toast.makeText(this, "Permissão de localização não concedida", Toast.LENGTH_SHORT).show();
            });

    /**
     * Ciclo de vida: carrega a interface, inicia o Places, liga os cliques e inicia o mapa.
     * @param savedInstanceState estado salvo pelo Android, quando disponível.
     */
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        detalhesLocal = new DetalhesLocalSheet(this);
        mapa = new MapaController(this, detalhesLocal::abrir);
        detalhesLocal.inicializarPlaces();
        configurarEventos();
        mapa.inicializar();
    }

    /** Liga os elementos do XML aos destinos já existentes no projeto. */
    private void configurarEventos() {
        findViewById(R.id.btnFiltrosHome).setOnClickListener(v -> abrirTelaFiltros());
        findViewById(R.id.btnEventosHome).setOnClickListener(v ->
                startActivity(new Intent(this, EventosIaActivity.class)));
        findViewById(R.id.btnCalendarioHome).setOnClickListener(v -> abrirCalendario());
        findViewById(R.id.btnMeusRoteirosHome).setOnClickListener(v -> abrirMeusRoteiros());
        findViewById(R.id.btnCriarRoteiroHome).setOnClickListener(v -> abrirCriarNovoRoteiro());
        findViewById(R.id.btnCentralizarHome).setOnClickListener(v -> mapa.centralizarSalvador());
        findViewById(R.id.btnMinhaLocalizacaoHome).setOnClickListener(v -> solicitarLocalizacao());

        // Abre a tela de perfil do usuário.
        findViewById(R.id.btnPerfilHome).setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, PerfilActivity.class)));

        findViewById(R.id.btnNotificacoesHome).setOnClickListener(v ->
                Toast.makeText(this, "Notificações ainda não integradas", Toast.LENGTH_SHORT).show());

        campoPesquisaHome = findViewById(R.id.campoPesquisaHome);
        findViewById(R.id.btnBuscarHome).setOnClickListener(v -> pesquisarLocal());
        campoPesquisaHome.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) { pesquisarLocal(); return true; }
            return false;
        });
    }

    /**
     * ============================================================
     * MÉTODO: mostrarMenuPerfil()
     * ============================================================
     *
     * OBJETIVO:
     * Exibir o menu de opções do perfil do usuário.
     *
     * FUNCIONALIDADES:
     * 1. Acessar a tela de Calendário.
     * 2. Abrir a confirmação de saída do aplicativo.
     *
     * OBSERVAÇÃO:
     * A opção "Cadastrar ponto turístico" foi removida,
     * pois os pontos turísticos serão cadastrados
     * diretamente no banco de dados pela equipe.
     *
     * @param ancora Componente visual utilizado para abrir o menu.
     */
    private void mostrarMenuPerfil(View ancora) {

        // Cria o menu associado ao botão de perfil.
        PopupMenu menu = new PopupMenu(this, ancora);

        // Opção 1: abrir calendário.
        menu.getMenu().add(0, 1, 0, "Calendário");

        // Opção 2: sair do aplicativo.
        menu.getMenu().add(0, 2, 1, "Sair");

        // Configura o comportamento das opções.
        menu.setOnMenuItemClickListener(item -> {

            // Abre a tela de calendário.
            if (item.getItemId() == 1) {
                abrirCalendario();
                return true;
            }

            // Abre a confirmação de saída.
            else if (item.getItemId() == 2) {
                abrirConfirmacaoSaida();
                return true;
            }

            return false;
        });

        // Exibe o menu na tela.
        menu.show();
    }

    /** Abre os filtros de pesquisa turística. */
    private void abrirTelaFiltros() {
        resultadoFiltros.launch(new Intent(this, FiltrosActivity.class));
    }

    /** Abre a lista de roteiros do usuário. */
    private void abrirMeusRoteiros() { startActivity(new Intent(this, MeusRoteirosActivity.class)); }

    /** Abre a criação de um novo roteiro. */
    private void abrirCriarNovoRoteiro() { startActivity(new Intent(this, CriarNovoRoteiroActivity.class)); }

    /** Abre a tela do calendário. */
    private void abrirCalendario() { startActivity(new Intent(this, CalendarioActivity.class)); }

    /** Exibe o diálogo existente, com a logo original. */
    private void abrirConfirmacaoSaida() { ConfirmacaoSaida.mostrar(this, R.drawable.logo_salcity); }

    /** Busca demonstrativa por nome: move a câmera até o local, sem API externa. */
    private void pesquisarLocal() {
        String busca = campoPesquisaHome.getText().toString().trim();
        if (busca.isEmpty()) { campoPesquisaHome.setError("Digite um local"); return; }
        if (!mapa.estaPronto()) { Toast.makeText(this, "Mapa indisponível", Toast.LENGTH_SHORT).show(); return; }
        LatLng destino = buscaLocal.buscar(busca);
        if (destino != null) mapa.focarLocal(destino);
        else Toast.makeText(this, "Busca demonstrativa: tente Pelourinho, Farol ou Mercado Modelo", Toast.LENGTH_LONG).show();
    }

    /** Só ativa a camada de localização com permissão concedida. */
    private void solicitarLocalizacao() {
        if (mapa.temPermissaoLocalizacao()) {
            mapa.ativarMinhaLocalizacao();
        } else {
            permissaoLocalizacao.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }
}
