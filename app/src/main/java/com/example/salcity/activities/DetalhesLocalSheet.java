package com.example.salcity.home;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.example.salcity.R;
import com.google.android.gms.maps.model.PointOfInterest;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.FetchPlaceRequest;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import java.util.Arrays;
import java.util.List;

/**
 * Places SDK + pop-up (BottomSheet) com os detalhes de um local tocado no mapa.
 * Responsabilidade única: buscar e exibir detalhes de locais.
 */
public class DetalhesLocalSheet {
    private final Activity activity;
    // Cliente do Places SDK, usado para buscar os detalhes dos locais tocados.
    private PlacesClient placesClient;

    public DetalhesLocalSheet(Activity activity) {
        this.activity = activity;
    }

    /** Inicializa o Places SDK reutilizando a chave de API declarada no AndroidManifest. */
    public void inicializarPlaces() {
        try {
            ApplicationInfo info = activity.getPackageManager()
                    .getApplicationInfo(activity.getPackageName(), PackageManager.GET_META_DATA);
            Bundle meta = info.metaData;
            String chave = meta == null ? null : meta.getString("com.google.android.geo.API_KEY");
            if (chave == null || chave.isEmpty()) {
                throw new IllegalStateException("Chave da API não encontrada no manifest");
            }
            if (!Places.isInitialized()) Places.initializeWithNewPlacesApiEnabled(activity.getApplicationContext(), chave);
            placesClient = Places.createClient(activity);
        } catch (Exception e) {
            Toast.makeText(activity, "Não foi possível iniciar o Places", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Abre um pop-up (BottomSheet) com os detalhes do local tocado, sem sair da Home.
     * @param poi local nativo do Google Maps que o usuário tocou.
     */
    public void abrir(PointOfInterest poi) {
        BottomSheetDialog dialogo = new BottomSheetDialog(activity);
        View conteudo = activity.getLayoutInflater().inflate(R.layout.local_desc, null);
        dialogo.setContentView(conteudo);

        TextView nome = conteudo.findViewById(R.id.txtNomeLocal);
        ProgressBar progresso = conteudo.findViewById(R.id.progressLocal);
        nome.setText(poi.name);
        dialogo.show();

        if (placesClient == null) { progresso.setVisibility(View.GONE); return; }

        List<Place.Field> campos = Arrays.asList(
                Place.Field.NAME,
                Place.Field.ADDRESS,
                Place.Field.RATING,
                Place.Field.USER_RATINGS_TOTAL,
                Place.Field.OPENING_HOURS,
                Place.Field.PHONE_NUMBER,
                Place.Field.WEBSITE_URI,
                Place.Field.EDITORIAL_SUMMARY);

        placesClient.fetchPlace(FetchPlaceRequest.newInstance(poi.placeId, campos))
                .addOnSuccessListener(resposta -> {
                    progresso.setVisibility(View.GONE);
                    Place p = resposta.getPlace();

                    preencher(conteudo, R.id.txtDescricaoLocal, p.getEditorialSummary());
                    preencher(conteudo, R.id.txtEnderecoLocal,
                            p.getAddress() == null ? null : "📍 " + p.getAddress());
                    if (p.getRating() != null) {
                        int total = p.getUserRatingsTotal() == null ? 0 : p.getUserRatingsTotal();
                        preencher(conteudo, R.id.txtNotaLocal,
                                "⭐ " + p.getRating() + " (" + total + " avaliações)");
                    }
                    if (p.getOpeningHours() != null && !p.getOpeningHours().getWeekdayText().isEmpty()) {
                        preencher(conteudo, R.id.txtHorarioLocal,
                                "🕒 " + TextUtils.join("\n", p.getOpeningHours().getWeekdayText()));
                    }
                    preencher(conteudo, R.id.txtTelefoneLocal,
                            p.getPhoneNumber() == null ? null : "📞 " + p.getPhoneNumber());
                    preencher(conteudo, R.id.txtSiteLocal,
                            p.getWebsiteUri() == null ? null : p.getWebsiteUri().toString());
                })
                .addOnFailureListener(e -> {
                    progresso.setVisibility(View.GONE);
                    Log.e("SalCity", "Falha ao buscar local: " + e.getMessage(), e);
                    Toast.makeText(activity, "Erro: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    /** Mostra o TextView apenas quando há conteúdo para exibir. */
    private void preencher(View raiz, int idTextView, String texto) {
        if (texto == null || texto.trim().isEmpty()) return;
        TextView tv = raiz.findViewById(idTextView);
        tv.setText(texto);
        tv.setVisibility(View.VISIBLE);
    }
}
