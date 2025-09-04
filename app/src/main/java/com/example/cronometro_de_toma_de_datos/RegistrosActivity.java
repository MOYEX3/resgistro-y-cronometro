package com.example.cronometro_de_toma_de_datos;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RegistrosActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private RecyclerView recyclerViewRegistros;
    private TextView textViewTotalRegistros, textViewConTiempo, textViewSinTiempo, textViewSinRegistros;
    private Button btnRefrescar, btnLimpiarTodo;
    private RegistrosAdapter adapter;
    private List<Registro> registros;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registros);

        inicializarComponentes();
        configurarRecyclerView();
        configurarListeners();
        cargarRegistros();
    }

    private void inicializarComponentes() {
        databaseHelper = new DatabaseHelper(this);

        // TextViews de estadísticas
        textViewTotalRegistros = findViewById(R.id.textViewTotalRegistros);
        textViewConTiempo = findViewById(R.id.textViewConTiempo);
        textViewSinTiempo = findViewById(R.id.textViewSinTiempo);
        textViewSinRegistros = findViewById(R.id.textViewSinRegistros);

        // Botones
        btnRefrescar = findViewById(R.id.btnRefrescar);
        btnLimpiarTodo = findViewById(R.id.btnLimpiarTodo);

        // RecyclerView
        recyclerViewRegistros = findViewById(R.id.recyclerViewRegistros);

        // Lista de registros
        registros = new ArrayList<>();
    }

    private void configurarRecyclerView() {
        adapter = new RegistrosAdapter(registros);
        recyclerViewRegistros.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewRegistros.setAdapter(adapter);
    }

    private void configurarListeners() {
        btnRefrescar.setOnClickListener(v -> cargarRegistros());

        btnLimpiarTodo.setOnClickListener(v -> mostrarDialogoConfirmacion());
    }

    private void cargarRegistros() {
        try {
            // Obtener registros de la base de datos
            registros = databaseHelper.obtenerListaRegistros();

            // Actualizar adapter
            adapter.actualizarRegistros(registros);

            // Actualizar estadísticas
            actualizarEstadisticas();

            // Mostrar/ocultar mensaje de sin registros
            if (registros.isEmpty()) {
                recyclerViewRegistros.setVisibility(View.GONE);
                textViewSinRegistros.setVisibility(View.VISIBLE);
            } else {
                recyclerViewRegistros.setVisibility(View.VISIBLE);
                textViewSinRegistros.setVisibility(View.GONE);
            }

        } catch (Exception e) {
            Toast.makeText(this, "Error al cargar registros: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void actualizarEstadisticas() {
        try {
            int total = databaseHelper.contarTotalRegistros();
            int conTiempo = databaseHelper.contarRegistrosConTiempo();
            int sinTiempo = databaseHelper.contarRegistrosSinTiempo();

            textViewTotalRegistros.setText("Total: " + total);
            textViewConTiempo.setText("Con tiempo: " + conTiempo);
            textViewSinTiempo.setText("Sin tiempo: " + sinTiempo);

        } catch (Exception e) {
            Toast.makeText(this, "Error al cargar estadísticas: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarDialogoConfirmacion() {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Está seguro de que desea eliminar TODOS los registros? Esta acción no se puede deshacer.")
                .setPositiveButton("Sí, eliminar todo", (dialog, which) -> limpiarTodosLosRegistros())
                .setNegativeButton("Cancelar", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void limpiarTodosLosRegistros() {
        try {
            databaseHelper.eliminarTodosLosRegistros();
            Toast.makeText(this, "Todos los registros han sido eliminados", Toast.LENGTH_SHORT).show();
            cargarRegistros(); // Recargar la lista vacía
        } catch (Exception e) {
            Toast.makeText(this, "Error al eliminar registros: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar registros cuando regresemos a esta activity
        cargarRegistros();
    }
}
