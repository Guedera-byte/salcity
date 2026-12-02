package com.example.salcity.home;

import android.Manifest;
import android.content.pm.PackageManager;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.salcity.R;
import com.example.salcity.model.HomeConfig;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.PointOfInterest;

/**
 * Cuida do Google Maps: inicialização, câmera e camada de localização do usuário.
 * Responsabilidade única: tudo que toca no objeto GoogleMap.
 */
public class MapaController implements OnMapReadyCallback {

    /** Avisado quando o usuário toca em um local nativo do mapa. */
    public interface OnLocalTocadoListener {
        void aoTocarLocal(PointOfInterest poi);
    }

    private final AppCompatActivity activity;
    private final OnLocalTocadoListener listener;
    // Pode ser nulo antes do callback onMapReady().
    private GoogleMap googleMap;

    public MapaController(AppCompatActivity activity, OnLocalTocadoListener listener) {
        this.activity = activity;
        this.listener = listener;
    }

    /** Inicializa o SupportMapFragment mantido com o ID original mapHome. */
    public void inicializar() {
        SupportMapFragment fragment = (SupportMapFragment) activity.getSupportFragmentManager().findFragmentById(R.id.mapHome);
        if (fragment != null) fragment.getMapAsync(this);
        else Toast.makeText(activity, "Componente do mapa não encontrado", Toast.LENGTH_LONG).show();
    }

    /**
     * Callback chamado pelo SDK quando o objeto GoogleMap está disponível.
     * Não garante, sozinho, que os blocos visuais do mapa foram baixados.
     */
    @Override public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        centralizarSalvador();
        googleMap.getUiSettings().setZoomGesturesEnabled(true);
        googleMap.getUiSettings().setScrollGesturesEnabled(true);
        googleMap.getUiSettings().setRotateGesturesEnabled(true);
        googleMap.getUiSettings().setMyLocationButtonEnabled(false);

        // Toque em qualquer local nativo do Google Maps (restaurantes, pontos turísticos etc.).
        googleMap.setOnPoiClickListener(poi -> listener.aoTocarLocal(poi));
    }

    /** true quando o GoogleMap já está disponível. */
    public boolean estaPronto() { return googleMap != null; }

    /** Retorna a câmera ao centro de Salvador; ignora se o mapa estiver indisponível. */
    public void centralizarSalvador() {
        if (googleMap != null) googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(HomeConfig.SALVADOR_CENTRO, HomeConfig.ZOOM_INICIAL));
    }

    /**
     * Move a câmera até uma coordenada (não adiciona marcadores).
     * @param local coordenada geográfica do destino.
     */
    public void focarLocal(LatLng local) {
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(local, HomeConfig.ZOOM_FOCO));
    }

    /** true quando a permissão de localização já foi concedida. */
    public boolean temPermissaoLocalizacao() {
        return ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Habilita o ponto azul da localização somente após confirmar permissão.
     * A localização depende dos serviços de localização do dispositivo.
     */
    @SuppressWarnings("MissingPermission")
    public void ativarMinhaLocalizacao() {
        if (googleMap == null) return;
        if (!temPermissaoLocalizacao()) return;
        googleMap.setMyLocationEnabled(true);
        // O botão nativo fica oculto; o ponto azul indica a localização, quando disponível.
        Toast.makeText(activity, "Localização ativada no mapa", Toast.LENGTH_SHORT).show();
    }
}
