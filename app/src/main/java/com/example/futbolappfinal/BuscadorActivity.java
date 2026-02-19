package com.example.futbolappfinal;

import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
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

public class BuscadorActivity extends AppCompatActivity implements SensorEventListener {

    private EditText etSearch;
    private Button btnSearch, btnIrVip;
    private TextView tvTeamName, tvFounded, tvStadiumName;
    private TextView tvGyroX, tvGyroY, tvGyroZ;
    private ImageView ivTeamBadge, ivStadium;

    private SensorManager sensorManager;
    private Sensor acelerometro;
    private float aceleracionActual;
    private float aceleracionUltima;
    private float sacudida;

    // Variable para guardar si el usuario es VIP o no
    private boolean esVip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buscador);

        // Recogemos el dato VIP del menú
        esVip = getIntent().getBooleanExtra("ES_VIP", false);

        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnIrVip = findViewById(R.id.btnIrVip);
        tvTeamName = findViewById(R.id.tvTeamName);
        tvFounded = findViewById(R.id.tvFounded);
        tvStadiumName = findViewById(R.id.tvStadiumName);
        ivTeamBadge = findViewById(R.id.ivTeamBadge);
        ivStadium = findViewById(R.id.ivStadium);

        tvGyroX = findViewById(R.id.tvGyroX);
        tvGyroY = findViewById(R.id.tvGyroY);
        tvGyroZ = findViewById(R.id.tvGyroZ);

        // Sensores
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        aceleracionActual = SensorManager.GRAVITY_EARTH;
        aceleracionUltima = SensorManager.GRAVITY_EARTH;
        sacudida = 0.00f;

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://www.thesportsdb.com/api/v1/json/3/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        FootballApi service = retrofit.create(FootballApi.class);

        btnSearch.setOnClickListener(v -> {
            String query = etSearch.getText().toString().trim();
            if (!query.isEmpty()) {
                esconderTeclado();
                buscarEquipo(service, query);
            } else {
                Toast.makeText(this, "Escribe un equipo", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- SENSORES ---
    @Override
    protected void onResume() {
        super.onResume();
        if (acelerometro != null) {
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        tvGyroX.setText(String.format("X: %.1f", x));
        tvGyroY.setText(String.format("Y: %.1f", y));
        tvGyroZ.setText(String.format("Z: %.1f", z));

        // Estabilizador: Mantiene el escudo derecho al girar el móvil
        if (ivTeamBadge != null) {
            float angulo = (float) Math.toDegrees(Math.atan2(x, y));
            ivTeamBadge.setRotation(angulo);
        }

        aceleracionUltima = aceleracionActual;
        aceleracionActual = (float) Math.sqrt((double) (x * x + y * y + z * z));
        float delta = aceleracionActual - aceleracionUltima;
        sacudida = sacudida * 0.9f + delta;

        // Borrar datos al sacudir
        if (sacudida > 12) {
            limpiarBuscador();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private void limpiarBuscador() {
        etSearch.setText("");
        tvTeamName.setText("");
        tvStadiumName.setText("");
        tvFounded.setText("");
        ivTeamBadge.setImageDrawable(null);
        ivStadium.setVisibility(View.GONE);
        btnIrVip.setVisibility(View.GONE); // Ocultar VIP
        Toast.makeText(this, "🧹 Búsqueda borrada", Toast.LENGTH_SHORT).show();
        sacudida = 0;
    }

    // --- BÚSQUEDA EN API ---
    private void buscarEquipo(FootballApi service, String query) {
        tvTeamName.setText("Buscando " + query + "...");
        tvFounded.setText("");
        ivTeamBadge.setImageDrawable(null);
        btnIrVip.setVisibility(View.GONE);

        service.searchTeams(query).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.body() != null && !response.body().get("teams").isJsonNull()) {
                    try {
                        JsonArray teamsArray = response.body().getAsJsonArray("teams");
                        JsonObject teamElegido = null;

                        // Filtro para coger el mejor escudo disponible
                        for (JsonElement t : teamsArray) {
                            JsonObject temp = t.getAsJsonObject();
                            if (tieneDato(temp, "strTeamBadge")) {
                                teamElegido = temp;
                                break;
                            }
                        }
                        if (teamElegido == null) {
                            for (JsonElement t : teamsArray) {
                                JsonObject temp = t.getAsJsonObject();
                                if (tieneDato(temp, "strTeamLogo")) {
                                    teamElegido = temp;
                                    break;
                                }
                            }
                        }
                        if (teamElegido == null) {
                            teamElegido = teamsArray.get(0).getAsJsonObject();
                        }

                        // Leer los datos
                        String idReal = obtenerTexto(teamElegido, "idTeam");
                        String nombre = obtenerTexto(teamElegido, "strTeam");
                        String estadio = obtenerTexto(teamElegido, "strStadium");
                        String anio = obtenerTexto(teamElegido, "intFormedYear");
                        String capacidad = obtenerTexto(teamElegido, "intStadiumCapacity");

                        String urlImagen = obtenerTexto(teamElegido, "strTeamBadge");
                        if (urlImagen.isEmpty()) urlImagen = obtenerTexto(teamElegido, "strTeamLogo");
                        if (urlImagen.isEmpty()) urlImagen = obtenerTexto(teamElegido, "strBadge");

                        // Pintar textos
                        tvTeamName.setText(nombre);
                        if (!capacidad.isEmpty() && !capacidad.equals("0")) {
                            tvStadiumName.setText(estadio + "\n(Aforo: " + capacidad + ")");
                        } else {
                            tvStadiumName.setText(estadio);
                        }

                        if (urlImagen.isEmpty()) {
                            tvFounded.setText("⚠️ El equipo no tiene fotos.");
                        } else {
                            tvFounded.setText("Fundado en: " + anio);
                        }

                        // Cargar Imagen
                        if (!isFinishing()) {
                            if (!urlImagen.isEmpty()) {
                                String safeUrl = urlImagen.replace("http:", "https:");
                                Glide.with(BuscadorActivity.this)
                                        .load(safeUrl)
                                        .override(500, 500)
                                        .error(android.R.drawable.ic_delete)
                                        .into(ivTeamBadge);
                            } else {
                                ivTeamBadge.setImageResource(android.R.drawable.ic_menu_gallery);
                            }
                            ivStadium.setVisibility(View.GONE);
                        }

                        // 🟢 LÓGICA VIP: Solo mostramos el botón si la variable esVip es true
                        if (esVip) {
                            btnIrVip.setVisibility(View.VISIBLE);
                            btnIrVip.setOnClickListener(view -> {
                                Intent intent = new Intent(BuscadorActivity.this, ResultadosVipActivity.class);
                                intent.putExtra("TEAM_ID", idReal);
                                intent.putExtra("TEAM_NAME", nombre);
                                startActivity(intent);
                            });
                        }

                    } catch (Exception e) {
                        tvTeamName.setText("Error procesando datos.");
                        e.printStackTrace();
                    }
                } else {
                    tvTeamName.setText("No encontrado.");
                    tvFounded.setText("Prueba a buscar el nombre completo");
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                tvTeamName.setText("Fallo de conexión.");
            }
        });
    }

    private boolean tieneDato(JsonObject json, String key) {
        return json.has(key) && !json.get(key).isJsonNull() && !json.get(key).getAsString().trim().isEmpty();
    }

    private String obtenerTexto(JsonObject json, String key) {
        if (json.has(key) && !json.get(key).isJsonNull()) {
            String texto = json.get(key).getAsString();
            if (texto != null) return texto.trim();
        }
        return "";
    }

    private void esconderTeclado() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}