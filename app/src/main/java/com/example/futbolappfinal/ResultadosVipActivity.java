package com.example.futbolappfinal;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ResultadosVipActivity extends AppCompatActivity {

    private TextView tvVipTeamName, tvStadiumName, tvFormedYear, tvCapacity, tvDescription, tvPlayers;
    private TextView tvUltimoPartido, tvProximoPartido;
    private ImageView ivStadiumHeader;
    private Button btnOpenMap, btnVolver;

    private FootballApi service;
    private String nombreEstadio = "";
    private String nombreEquipo = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultados_vip);

        // Vincular componentes
        tvVipTeamName = findViewById(R.id.tvVipTeamName);
        tvStadiumName = findViewById(R.id.tvStadiumName);
        tvFormedYear = findViewById(R.id.tvFormedYear);
        tvCapacity = findViewById(R.id.tvCapacity);
        tvDescription = findViewById(R.id.tvDescription);
        tvPlayers = findViewById(R.id.tvPlayers);
        tvUltimoPartido = findViewById(R.id.tvUltimoPartido);
        tvProximoPartido = findViewById(R.id.tvProximoPartido);
        ivStadiumHeader = findViewById(R.id.ivStadiumHeader);
        btnOpenMap = findViewById(R.id.btnOpenMap);
        btnVolver = findViewById(R.id.btnVolver);

        if (btnVolver != null) btnVolver.setOnClickListener(v -> finish());

        // Extraer datos del intent
        String teamId = getIntent().getStringExtra("TEAM_ID");
        String teamName = getIntent().getStringExtra("TEAM_NAME");

        tvVipTeamName.setText(teamName);
        nombreEquipo = teamName;

        // Iniciar API
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://www.thesportsdb.com/api/v1/json/3/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        service = retrofit.create(FootballApi.class);

        // Iniciar descargas
        if (teamName != null) cargarDatosPrincipales(teamName);
        if (teamId != null) {
            cargarPlantilla(teamId);
            cargarUltimoPartidoEnCasa(teamId);
            tvProximoPartido.setText("🔒 Función reservada para API Premium.");
        }

        // Botón Mapa
        btnOpenMap.setOnClickListener(v -> {
            String destino = "Estadio " + (nombreEstadio.isEmpty() ? nombreEquipo : nombreEstadio);
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(destino));
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            try { startActivity(mapIntent); }
            catch (Exception e) { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/" + Uri.encode(destino)))); }
        });
    }

    private void cargarDatosPrincipales(String nombre) {
        service.searchTeams(nombre).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        JsonArray teams = response.body().getAsJsonArray("teams");
                        if (teams != null && teams.size() > 0) {
                            JsonObject team = teams.get(0).getAsJsonObject();

                            nombreEstadio = obtenerTexto(team, "strStadium");
                            tvStadiumName.setText(nombreEstadio);
                            tvFormedYear.setText(obtenerTexto(team, "intFormedYear"));
                            tvCapacity.setText(obtenerTexto(team, "intStadiumCapacity"));

                            // BUSCA PRIMERO EN ESPAÑOL
                            String desc = tieneDato(team, "strDescriptionES") ? team.get("strDescriptionES").getAsString() : obtenerTexto(team, "strDescriptionEN");
                            tvDescription.setText(desc.isEmpty() ? "Sin descripción disponible." : desc);

                            // --- CARGA DE LA IMAGEN EXACTAMENTE IGUAL QUE EN TU BUSCADOR ---
                            String urlImagen = obtenerTexto(team, "strTeamBadge");
                            if (urlImagen.isEmpty()) urlImagen = obtenerTexto(team, "strTeamLogo");
                            if (urlImagen.isEmpty()) urlImagen = obtenerTexto(team, "strBadge");

                            if (!isFinishing()) {
                                if (!urlImagen.isEmpty()) {
                                    String safeUrl = urlImagen.replace("http:", "https:");

                                    // Quitamos el fondo azul
                                    ivStadiumHeader.setBackgroundColor(android.graphics.Color.TRANSPARENT);

                                    Glide.with(ResultadosVipActivity.this)
                                            .load(safeUrl)
                                            .override(500, 500)
                                            .error(android.R.drawable.ic_menu_gallery)
                                            .into(ivStadiumHeader);
                                } else {
                                    ivStadiumHeader.setImageResource(android.R.drawable.ic_menu_gallery);
                                }
                            }
                        }
                    } catch (Exception e) { Log.e("VIP", "Error", e); }
                }
            }
            @Override public void onFailure(Call<JsonObject> call, Throwable t) {}
        });
    }

    private void cargarPlantilla(String teamId) {
        service.getPlayers(teamId).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    if (response.body() != null && response.body().has("player")) {
                        JsonArray players = response.body().getAsJsonArray("player");
                        if (players != null && players.size() > 0) {
                            StringBuilder sb = new StringBuilder();
                            for (JsonElement p : players) {
                                JsonObject pl = p.getAsJsonObject();
                                String nombreJugador = pl.get("strPlayer").getAsString();
                                String posIngles = pl.get("strPosition").getAsString();

                                // ¡TRADUCIMOS LA POSICIÓN CON LOS AJUSTES NUEVOS!
                                String posEspanol = traducirPosicion(posIngles);

                                sb.append("⚡ ").append(nombreJugador).append("  (").append(posEspanol).append(")\n");
                            }
                            tvPlayers.setText(sb.toString());
                        } else { tvPlayers.setText("Plantilla no disponible."); }
                    }
                } catch (Exception e) { tvPlayers.setText("Error al cargar."); }
            }
            @Override public void onFailure(Call<JsonObject> call, Throwable t) { tvPlayers.setText("Error conexión."); }
        });
    }

    private void cargarUltimoPartidoEnCasa(String teamId) {
        tvUltimoPartido.setText("Buscando...");
        service.getLastMatches(teamId).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    if (response.isSuccessful() && response.body() != null && response.body().has("results") && !response.body().get("results").isJsonNull()) {
                        JsonArray resultados = response.body().getAsJsonArray("results");
                        boolean encontrado = false;

                        for (JsonElement r : resultados) {
                            JsonObject partido = r.getAsJsonObject();
                            String idLocal = obtenerTexto(partido, "idHomeTeam");

                            if (idLocal.equals(teamId)) {
                                String visitante = obtenerTexto(partido, "strAwayTeam");
                                String golesL = obtenerTexto(partido, "intHomeScore");
                                String golesV = obtenerTexto(partido, "intAwayScore");
                                String competicion = obtenerTexto(partido, "strLeague");

                                tvUltimoPartido.setText("🏆 Competición: " + competicion + "\n🏠 " + nombreEquipo + " " + golesL + " - " + golesV + " " + visitante);
                                encontrado = true;
                                break;
                            }
                        }
                        if (!encontrado) tvUltimoPartido.setText("Los últimos partidos fueron fuera de casa.");
                    } else { tvUltimoPartido.setText("No hay datos recientes."); }
                } catch (Exception e) { tvUltimoPartido.setText("Error al cargar."); }
            }
            @Override public void onFailure(Call<JsonObject> call, Throwable t) { tvUltimoPartido.setText("Error de red."); }
        });
    }

    // --- TRADUCTOR ACTUALIZADO ---
    private String traducirPosicion(String pos) {
        if (pos == null || pos.isEmpty()) return "Desconocido";
        String posicion = pos.toLowerCase();

        if (posicion.contains("goalkeeper") || posicion.contains("keeper")) return "Portero";
        if (posicion.contains("defender") || posicion.contains("back")) return "Defensa";
        if (posicion.contains("midfield")) return "Centrocampista";
        // Solución específica para Ángel Ortiz ("Attacker")
        if (posicion.contains("attacker")) return "Extremo / Lateral";
        if (posicion.contains("forward") || posicion.contains("striker")) return "Delantero";
        if (posicion.contains("wing")) return "Extremo";

        return pos;
    }

    private boolean tieneDato(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() && !obj.get(key).getAsString().trim().isEmpty();
    }

    private String obtenerTexto(JsonObject obj, String key) {
        return tieneDato(obj, key) ? obj.get(key).getAsString() : "";
    }
}