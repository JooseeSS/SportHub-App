package com.example.futbolappfinal;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class PizarraActivity extends AppCompatActivity {

    private DrawingView drawingView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pizarra);

        // Vinculamos nuestro lienzo personalizado
        drawingView = findViewById(R.id.drawingView);

        // Vinculamos el botón de borrar
        Button btnClear = findViewById(R.id.btnLimpiarPizarra);

        // Acción del botón borrar
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Llamamos al método público que creamos en DrawingView
                drawingView.clearCanvas();
            }
        });
    }
}