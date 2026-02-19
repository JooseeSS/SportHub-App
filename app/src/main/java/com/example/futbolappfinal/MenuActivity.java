package com.example.futbolappfinal;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        // Vinculamos todas las tarjetas [cite: 2026-01-26]
        CardView cardBuscador = findViewById(R.id.cardBuscador);
        CardView cardVip = findViewById(R.id.cardVip);
        CardView cardPizarra = findViewById(R.id.cardPizarra);
        CardView cardCamara = findViewById(R.id.cardCamara);

        // Vinculamos los textos que vamos a cambiar si no son VIP [cite: 2026-01-26]
        TextView tvTextoVip = findViewById(R.id.tvTextoVip);
        TextView tvTextoPizarra = findViewById(R.id.tvTextoPizarra);

        // Comprobamos la llave VIP del Login [cite: 2026-01-26]
        boolean esVip = getIntent().getBooleanExtra("ES_VIP", false);

        // Bloqueo visual si el usuario es estándar
        if (!esVip) {
            cardVip.setCardBackgroundColor(Color.parseColor("#2C2C2C"));
            tvTextoVip.setTextColor(Color.parseColor("#7F7F7F"));
            tvTextoVip.setText("🔒 ÁREA VIP (Bloqueada)");

            cardPizarra.setCardBackgroundColor(Color.parseColor("#2C2C2C"));
            tvTextoPizarra.setTextColor(Color.parseColor("#7F7F7F"));
            tvTextoPizarra.setText("🔒 PIZARRA TÁCTICA (Bloqueada)");
        }

        // Acciones de clic [cite: 2026-01-26]
        cardBuscador.setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, BuscadorActivity.class);
            intent.putExtra("ES_VIP", esVip);
            startActivity(intent);
        });

        cardVip.setOnClickListener(v -> {
            if (esVip) {
                Toast.makeText(this, "Busca un equipo para generar su informe VIP.", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MenuActivity.this, BuscadorActivity.class);
                intent.putExtra("ES_VIP", true);
                startActivity(intent);
            } else {
                mostrarMensajeBloqueo();
            }
        });

        cardPizarra.setOnClickListener(v -> {
            if (esVip) {
                // Entrada directa a la pizarra táctica [cite: 2026-01-26]
                startActivity(new Intent(MenuActivity.this, PizarraActivity.class));
            } else {
                mostrarMensajeBloqueo();
            }
        });

        cardCamara.setOnClickListener(v -> {
            startActivity(new Intent(MenuActivity.this, capturarfoto.class));
        });
    }

    // Mensaje estándar para accesos denegados [cite: 2026-01-26]
    private void mostrarMensajeBloqueo() {
        Toast.makeText(this, "🔒 Esta zona es exclusiva para miembros del IES Camas.", Toast.LENGTH_LONG).show();
    }
}