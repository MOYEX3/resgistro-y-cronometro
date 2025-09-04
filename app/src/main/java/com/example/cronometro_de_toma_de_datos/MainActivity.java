package com.example.cronometro_de_toma_de_datos;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.DecimalFormat;
import java.util.concurrent.Executor;

public class MainActivity extends AppCompatActivity {

    // Views
    private RadioGroup radioGroupNacionalidad, radioGroupSexo;
    private RadioButton radioGuatemala, radioEstadosUnidos, radioOtroPais;
    private RadioButton radioMasculino, radioFemenino;
    private TextInputLayout layoutOtroPais;
    private TextInputEditText editTextOtroPais, editTextNombre, editTextApellido;
    private TextView textViewBiometria, textViewCronometro, textViewResultado;
    private View layoutBiometria;
    private Button btnHuellaDigital, btnReconocimientoFacial, btnTomarFoto;
    private Button btnComenzar, btnFinalizar, btnNuevoRegistro, btnGuardarBasico, btnVerRegistros;

    // Variables de control
    private DatabaseHelper databaseHelper;
    private boolean cronometroActivo = false;
    private long tiempoInicio = 0;
    private Handler handler = new Handler();
    private Runnable runnable;
    private DecimalFormat decimalFormat = new DecimalFormat("#.##");
    private boolean esExtranjeroValido = false;
    private String tipoRegistroBiometrico = "";

    // Biometría
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;
    private Executor executor;

    // Constantes
    private static final int REQUEST_CAMERA_PERMISSION = 200;
    private static final int REQUEST_IMAGE_CAPTURE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        inicializarComponentes();
        configurarListeners();
        configurarBiometria();
    }

    private void inicializarComponentes() {
        // RadioGroups
        radioGroupNacionalidad = findViewById(R.id.radioGroupNacionalidad);
        radioGroupSexo = findViewById(R.id.radioGroupSexo);

        // RadioButtons
        radioGuatemala = findViewById(R.id.radioGuatemala);
        radioEstadosUnidos = findViewById(R.id.radioEstadosUnidos);
        radioOtroPais = findViewById(R.id.radioOtroPais);
        radioMasculino = findViewById(R.id.radioMasculino);
        radioFemenino = findViewById(R.id.radioFemenino);

        // Layouts y EditTexts
        layoutOtroPais = findViewById(R.id.layoutOtroPais);
        editTextOtroPais = findViewById(R.id.editTextOtroPais);
        editTextNombre = findViewById(R.id.editTextNombre);
        editTextApellido = findViewById(R.id.editTextApellido);

        // TextViews
        textViewBiometria = findViewById(R.id.textViewBiometria);
        textViewCronometro = findViewById(R.id.textViewCronometro);
        textViewResultado = findViewById(R.id.textViewResultado);

        // Layouts
        layoutBiometria = findViewById(R.id.layoutBiometria);

        // Botones
        btnHuellaDigital = findViewById(R.id.btnHuellaDigital);
        btnReconocimientoFacial = findViewById(R.id.btnReconocimientoFacial);
        btnTomarFoto = findViewById(R.id.btnTomarFoto);
        btnComenzar = findViewById(R.id.btnComenzar);
        btnFinalizar = findViewById(R.id.btnFinalizar);
        btnNuevoRegistro = findViewById(R.id.btnNuevoRegistro);
        btnGuardarBasico = findViewById(R.id.btnGuardarBasico);
        btnVerRegistros = findViewById(R.id.btnVerRegistros);

        // Base de datos
        databaseHelper = new DatabaseHelper(this);
    }

    private void configurarListeners() {
        // Listener para nacionalidad
        radioGroupNacionalidad.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioOtroPais) {
                layoutOtroPais.setVisibility(View.VISIBLE);
                mostrarSeccionBiometria(true);
                btnGuardarBasico.setVisibility(View.GONE);
                esExtranjeroValido = true;
            } else {
                layoutOtroPais.setVisibility(View.GONE);
                mostrarSeccionBiometria(false);
                btnGuardarBasico.setVisibility(View.VISIBLE);
                esExtranjeroValido = false;

                if (cronometroActivo) {
                    detenerCronometro();
                }
            }
        });

        // Botones biométricos
        btnHuellaDigital.setOnClickListener(v -> iniciarCapturaBiometrica("huella"));
        btnReconocimientoFacial.setOnClickListener(v -> iniciarCapturaBiometrica("facial"));
        btnTomarFoto.setOnClickListener(v -> tomarFotografia());

        // Botones manuales
        btnComenzar.setOnClickListener(v -> iniciarCronometroManual());
        btnFinalizar.setOnClickListener(v -> finalizarRegistro());
        btnNuevoRegistro.setOnClickListener(v -> reiniciarFormulario());

        // Botón para guardar datos básicos (Guatemala/Estados Unidos)
        btnGuardarBasico.setOnClickListener(v -> guardarDatosBasicos());

        // Botón para ver registros guardados
        btnVerRegistros.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegistrosActivity.class);
            startActivity(intent);
        });
    }

    private void configurarBiometria() {
        executor = ContextCompat.getMainExecutor(this);
        biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                Toast.makeText(MainActivity.this, "Error de autenticación: " + errString, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                finalizarRegistro();
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Toast.makeText(MainActivity.this, "Autenticación fallida", Toast.LENGTH_SHORT).show();
            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Captura Biométrica")
                .setSubtitle("Use su huella digital o reconocimiento facial")
                .setNegativeButtonText("Cancelar")
                .build();
    }

    private void mostrarSeccionBiometria(boolean mostrar) {
        int visibility = mostrar ? View.VISIBLE : View.GONE;
        textViewBiometria.setVisibility(visibility);
        layoutBiometria.setVisibility(visibility);
    }

    private void iniciarCapturaBiometrica(String tipo) {
        if (!validarCampos()) {
            return;
        }

        tipoRegistroBiometrico = tipo;

        // Verificar disponibilidad de biometría
        BiometricManager biometricManager = BiometricManager.from(this);
        switch (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)) {
            case BiometricManager.BIOMETRIC_SUCCESS:
                iniciarCronometro();
                biometricPrompt.authenticate(promptInfo);
                break;
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
                Toast.makeText(this, "No hay hardware biométrico disponible", Toast.LENGTH_SHORT).show();
                break;
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
                Toast.makeText(this, "Hardware biométrico no disponible", Toast.LENGTH_SHORT).show();
                break;
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                Toast.makeText(this, "No hay datos biométricos registrados", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private void tomarFotografia() {
        if (!validarCampos()) {
            return;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
            return;
        }

        tipoRegistroBiometrico = "fotografia";
        iniciarCronometro();

        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        }
    }

    private void iniciarCronometroManual() {
        if (!validarCampos()) {
            return;
        }

        tipoRegistroBiometrico = "manual";
        iniciarCronometro();
        btnComenzar.setEnabled(false);
        btnFinalizar.setEnabled(true);
    }

    private void iniciarCronometro() {
        if (cronometroActivo) return;

        cronometroActivo = true;
        tiempoInicio = System.currentTimeMillis();
        textViewCronometro.setVisibility(View.VISIBLE);

        runnable = new Runnable() {
            @Override
            public void run() {
                if (cronometroActivo) {
                    long tiempoTranscurrido = System.currentTimeMillis() - tiempoInicio;
                    double segundos = tiempoTranscurrido / 1000.0;
                    textViewCronometro.setText("Tiempo: " + decimalFormat.format(segundos) + " segundos");
                    handler.postDelayed(this, 100);
                }
            }
        };
        handler.post(runnable);
    }

    private void detenerCronometro() {
        cronometroActivo = false;
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }

    private void finalizarRegistro() {
        if (!validarCampos()) {
            return;
        }

        detenerCronometro();

        String nombre = editTextNombre.getText().toString().trim();
        String apellido = editTextApellido.getText().toString().trim();
        String sexo = radioMasculino.isChecked() ? "Masculino" : "Femenino";
        String nacionalidad = obtenerNacionalidad();

        Double tiempoSegundos = null;
        if (esExtranjeroValido && tiempoInicio > 0) {
            long tiempoTranscurrido = System.currentTimeMillis() - tiempoInicio;
            tiempoSegundos = tiempoTranscurrido / 1000.0;
        }

        // Guardar en base de datos
        long resultado = databaseHelper.insertarRegistro(nombre, apellido, sexo, nacionalidad, tipoRegistroBiometrico, tiempoSegundos);

        if (resultado != -1) {
            String mensaje;
            if (esExtranjeroValido && tiempoSegundos != null) {
                mensaje = "Registro completado exitosamente.\nTiempo total: " + decimalFormat.format(tiempoSegundos) + " segundos";
            } else {
                mensaje = "Registro completado exitosamente.\n(No se cronometró - Guatemala/Estados Unidos)";
            }

            textViewResultado.setText(mensaje);
            textViewResultado.setVisibility(View.VISIBLE);
            btnNuevoRegistro.setVisibility(View.VISIBLE);

            // Deshabilitar formulario
            deshabilitarFormulario();
        } else {
            Toast.makeText(this, "Error al guardar el registro", Toast.LENGTH_SHORT).show();
        }

        btnComenzar.setEnabled(true);
        btnFinalizar.setEnabled(false);
    }

    private boolean validarCampos() {
        if (radioGroupNacionalidad.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Seleccione una nacionalidad", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (radioOtroPais.isChecked() && editTextOtroPais.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Especifique el país", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (editTextNombre.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Ingrese el nombre", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (editTextApellido.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Ingrese el apellido", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (radioGroupSexo.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Seleccione el sexo", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private String obtenerNacionalidad() {
        if (radioGuatemala.isChecked()) {
            return "Guatemala";
        } else if (radioEstadosUnidos.isChecked()) {
            return "Estados Unidos";
        } else {
            return editTextOtroPais.getText().toString().trim();
        }
    }

    private void deshabilitarFormulario() {
        radioGroupNacionalidad.setEnabled(false);
        layoutOtroPais.setEnabled(false);
        editTextNombre.setEnabled(false);
        editTextApellido.setEnabled(false);
        radioGroupSexo.setEnabled(false);
        btnHuellaDigital.setEnabled(false);
        btnReconocimientoFacial.setEnabled(false);
        btnTomarFoto.setEnabled(false);
        btnComenzar.setEnabled(false);
        btnFinalizar.setEnabled(false);
        btnGuardarBasico.setEnabled(false);
    }

    private void guardarDatosBasicos() {
        if (!validarCampos()) {
            return;
        }

        String nombre = editTextNombre.getText().toString().trim();
        String apellido = editTextApellido.getText().toString().trim();
        String sexo = radioMasculino.isChecked() ? "Masculino" : "Femenino";
        String nacionalidad = obtenerNacionalidad();

        // Para Guatemala/Estados Unidos no se cronometra
        tipoRegistroBiometrico = "datos_basicos";

        // Guardar en base de datos sin tiempo
        long resultado = databaseHelper.insertarRegistro(nombre, apellido, sexo, nacionalidad, tipoRegistroBiometrico, null);

        if (resultado != -1) {
            String mensaje = "Registro completado exitosamente.\n(No se cronometró - " + nacionalidad + ")";
            textViewResultado.setText(mensaje);
            textViewResultado.setVisibility(View.VISIBLE);
            btnNuevoRegistro.setVisibility(View.VISIBLE);

            // Deshabilitar formulario
            deshabilitarFormulario();
        } else {
            Toast.makeText(this, "Error al guardar el registro", Toast.LENGTH_SHORT).show();
        }
    }

    private void reiniciarFormulario() {
        // Limpiar campos
        radioGroupNacionalidad.clearCheck();
        radioGroupSexo.clearCheck();
        editTextOtroPais.setText("");
        editTextNombre.setText("");
        editTextApellido.setText("");

        // Ocultar secciones
        layoutOtroPais.setVisibility(View.GONE);
        mostrarSeccionBiometria(false);
        textViewCronometro.setVisibility(View.GONE);
        textViewResultado.setVisibility(View.GONE);
        btnNuevoRegistro.setVisibility(View.GONE);
        btnGuardarBasico.setVisibility(View.GONE);

        // Habilitar formulario
        radioGroupNacionalidad.setEnabled(true);
        layoutOtroPais.setEnabled(true);
        editTextNombre.setEnabled(true);
        editTextApellido.setEnabled(true);
        radioGroupSexo.setEnabled(true);
        btnHuellaDigital.setEnabled(true);
        btnReconocimientoFacial.setEnabled(true);
        btnTomarFoto.setEnabled(true);
        btnComenzar.setEnabled(true);
        btnFinalizar.setEnabled(false);
        btnGuardarBasico.setEnabled(true);

        // Reset variables
        cronometroActivo = false;
        tiempoInicio = 0;
        esExtranjeroValido = false;
        tipoRegistroBiometrico = "";

        textViewCronometro.setText("Tiempo: 0.0 segundos");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            Bundle extras = data.getExtras();
            Bitmap imageBitmap = (Bitmap) extras.get("data");
            // La imagen se capturó exitosamente, finalizar registro
            finalizarRegistro();
        } else {
            // Se canceló la captura de imagen, detener cronómetro
            detenerCronometro();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                tomarFotografia();
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
