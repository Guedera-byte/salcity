package com.example.salcity.data;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;

/*
 * =====================================================
 * PROJETO: SALCITY
 * CLASSE: UsuarioRepositoryApi
 *
 * Cadastro REAL: valida os dados e envia ao backend
 * (POST /auth/register). É o backend que grava a conta
 * na tabela "usuario" (e os aceites em "consentimento").
 *
 * A senha vai somente pela conexão HTTPS e é transformada
 * em hash no servidor. O app não guarda a senha.
 * =====================================================
 */
public class UsuarioRepositoryApi implements UsuarioRepository {

    // Versão dos documentos que o usuário aceitou (consentimento.versao_documento).
    public static final String VERSAO_DOCUMENTOS = "1.0";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    public void cadastrar(String nome, String email, String senha, CadastroCallback callback) {

        String problema = ValidadorCadastro.validar(nome, email, senha, senha);
        if (problema != null) {
            mainHandler.post(() -> callback.onErro(problema));
            return;
        }

        JSONObject corpo = new JSONObject();
        try {
            corpo.put("nome", nome.trim());
            // O banco exige e-mail em minúsculas.
            corpo.put("email", email.trim().toLowerCase(Locale.ROOT));
            corpo.put("senha", senha);
            corpo.put("aceitouTermos", true);
            corpo.put("versaoDocumentos", VERSAO_DOCUMENTOS);
        } catch (JSONException e) {
            mainHandler.post(() -> callback.onErro("Não foi possível montar o cadastro."));
            return;
        }

        // SalCityAiApi já responde na thread principal.
        SalCityAiApi.registrarUsuario(corpo, new SalCityAiApi.Callback() {
            @Override
            public void onSuccess(JSONObject data) {
                callback.onSucesso(data.optLong("id", 0L));
            }

            @Override
            public void onError(String message) {
                callback.onErro(message);
            }
        });
    }
}
