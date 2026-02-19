package com.example.futbolappfinal;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class capturarfoto extends AppCompatActivity {

    private ImageView imageViewFoto;
    private TextView tvFechaFoto, tvInstruccion;
    private Button btnTomarFoto, btnNuevaFoto;
    private Uri imagenUriHD;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_capturarfoto);

        // Vincular componentes
        imageViewFoto = findViewById(R.id.imageViewFoto);
        tvFechaFoto = findViewById(R.id.tvFechaFoto);
        tvInstruccion = findViewById(R.id.tvInstruccion);
        btnTomarFoto = findViewById(R.id.btnTomarFoto);
        btnNuevaFoto = findViewById(R.id.btnNuevaFoto);

        // Preparar el lanzador de cámara
        ActivityResultLauncher<Intent> lanzadorCamara = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        try {
                            Bitmap bitmapHD;
                            if (Build.VERSION.SDK_INT >= 28) {
                                ImageDecoder.Source source = ImageDecoder.createSource(this.getContentResolver(), imagenUriHD);
                                bitmapHD = ImageDecoder.decodeBitmap(source);
                            } else {
                                bitmapHD = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imagenUriHD);
                            }

                            // Mostrar la foto HD
                            imageViewFoto.setImageBitmap(bitmapHD);

                            // Actualizar la interfaz
                            tvInstruccion.setVisibility(View.GONE);
                            btnTomarFoto.setVisibility(View.GONE);
                            btnNuevaFoto.setVisibility(View.VISIBLE);

                            String fechaActual = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
                            tvFechaFoto.setText(fechaActual);
                            tvFechaFoto.setVisibility(View.VISIBLE);

                            // --- EL MENSAJE QUE QUERÍAS ---
                            Toast.makeText(this, "Recuerdo guardado", Toast.LENGTH_SHORT).show();

                        } catch (IOException e) {
                            Toast.makeText(this, "Error al cargar la foto", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Foto cancelada", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        btnTomarFoto.setOnClickListener(v -> abrirCamaraHD(lanzadorCamara));
        btnNuevaFoto.setOnClickListener(v -> abrirCamaraHD(lanzadorCamara));
    }

    private void abrirCamaraHD(ActivityResultLauncher<Intent> lanzador) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Recuerdo VIP");
        values.put(MediaStore.Images.Media.DESCRIPTION, "Capturada desde SportHup");

        imagenUriHD = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, imagenUriHD);

        try {
            lanzador.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Error al abrir la cámara.", Toast.LENGTH_LONG).show();
        }
    }
}