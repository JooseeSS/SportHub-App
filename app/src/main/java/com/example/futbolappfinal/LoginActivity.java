package com.example.futbolappfinal;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;
import androidx.appcompat.app.AppCompatActivity;

// IMPORTACIONES DE FIREBASE
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private VideoView videoBackground;
    private EditText etUser, etPassword, etConfirmPassword;
    private Button btnEntrar;
    private TextView tvTituloLogin, tvCambiarModo;

    private FirebaseAuth mAuth; // El motor de la base de datos
    private boolean modoRegistro = false; // Empezamos en modo Iniciar Sesión

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 1. Inicializar Firebase
        mAuth = FirebaseAuth.getInstance();

        // 🟢 FORZAR CIERRE DE SESIÓN:
        // Cerramos cualquier sesión guardada para que siempre pida Login/Registro.
        // Así podrás crear todos los usuarios de prueba que necesites.
        mAuth.signOut();

        // 2. Configurar el vídeo de fondo
        videoBackground = findViewById(R.id.videoBackground);
        String path = "android.resource://" + getPackageName() + "/" + R.raw.intro;
        videoBackground.setVideoURI(Uri.parse(path));
        videoBackground.setOnPreparedListener(mp -> {
            mp.setLooping(true);
            videoBackground.start();
        });

        // 3. Vincular interfaz
        etUser = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnEntrar = findViewById(R.id.btnEntrar);
        tvTituloLogin = findViewById(R.id.tvTituloLogin);
        tvCambiarModo = findViewById(R.id.tvCambiarModo);

        // 4. Cambiar entre Iniciar Sesión y Registro
        tvCambiarModo.setOnClickListener(v -> {
            if (modoRegistro) {
                // Volver a modo Iniciar Sesión
                modoRegistro = false;
                tvTituloLogin.setText("INICIAR SESIÓN");
                btnEntrar.setText("ENTRAR");
                etConfirmPassword.setVisibility(View.GONE);
                tvCambiarModo.setText("¿Aún no te has registrado? Crea una cuenta aquí");
            } else {
                // Pasar a modo Registro
                modoRegistro = true;
                tvTituloLogin.setText("CREAR CUENTA");
                btnEntrar.setText("REGISTRARSE");
                etConfirmPassword.setVisibility(View.VISIBLE);
                tvCambiarModo.setText("¿Ya tienes cuenta? Inicia sesión aquí");
            }
        });

        // 5. Botón principal (Hace de Login o de Registro según el modo)
        btnEntrar.setOnClickListener(v -> {
            String email = etUser.getText().toString().trim().toLowerCase();
            String pass1 = etPassword.getText().toString();

            if (email.isEmpty() || pass1.isEmpty()) {
                Toast.makeText(this, "Por favor, rellena todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (modoRegistro) {
                // --- LÓGICA DE REGISTRO EN LA BASE DE DATOS ---
                String pass2 = etConfirmPassword.getText().toString();

                if (!pass1.equals(pass2)) {
                    Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (pass1.length() < 6) {
                    Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
                    return;
                }

                btnEntrar.setText("Registrando..."); // Feedback visual

                mAuth.createUserWithEmailAndPassword(email, pass1)
                        .addOnCompleteListener(this, task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(this, "¡Cuenta creada con éxito!", Toast.LENGTH_SHORT).show();
                                accederAlMenu(email);
                            } else {
                                Toast.makeText(this, "Error al registrar: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                                btnEntrar.setText("REGISTRARSE");
                            }
                        });

            } else {
                // --- LÓGICA DE INICIO DE SESIÓN EN LA BASE DE DATOS ---
                btnEntrar.setText("Iniciando...");

                mAuth.signInWithEmailAndPassword(email, pass1)
                        .addOnCompleteListener(this, task -> {
                            if (task.isSuccessful()) {
                                accederAlMenu(email);
                            } else {
                                Toast.makeText(this, "Credenciales incorrectas o usuario no registrado", Toast.LENGTH_LONG).show();
                                btnEntrar.setText("ENTRAR");
                            }
                        });
            }
        });
    }

    // Método que evalúa los privilegios VIP y te manda al Menú
    private void accederAlMenu(String email) {
        Intent intent = new Intent(this, MenuActivity.class);

        if (email != null && email.endsWith("@iescamas.es")) {
            Toast.makeText(this, "¡Bienvenido Director Deportivo del IES Camas!", Toast.LENGTH_SHORT).show(); 
            intent.putExtra("ES_VIP", true);
        } else {
            Toast.makeText(this, "Bienvenido, Aficionado", Toast.LENGTH_SHORT).show();
            intent.putExtra("ES_VIP", false);
        }

        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (videoBackground != null) {
            videoBackground.start();
        }
    }
}