package com.example.practicaexamen;

import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private List<Entrenamiento> entrenamientos;
    private static final String KEY_ENTRENAMIENTOS = "entrenamientos_list";
    private static final String KEY_SELECTED_ENTRENAMIENTO = "selected_entrenamiento";
    private Entrenamiento entrenamientoSeleccionado;
    private boolean isDualPane = false;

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

        // Detectar si estamos en modo landscape (dos paneles)
        isDualPane = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;

        // Restaurar o inicializar lista de entrenamientos
        if (savedInstanceState != null) {
            // Restaurar la lista guardada
            entrenamientos = (ArrayList<Entrenamiento>) savedInstanceState.getSerializable(KEY_ENTRENAMIENTOS);
            entrenamientoSeleccionado = (Entrenamiento) savedInstanceState.getSerializable(KEY_SELECTED_ENTRENAMIENTO);
        }

        if (entrenamientos == null) {
            entrenamientos = new ArrayList<>();
            inicializarEntrenamientos();
        }

        // Cargar fragments según la orientación SIEMPRE (incluso al rotar)
        if (isDualPane) {
            // Modo landscape: cargar ambos fragments
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragmentContainerLeft, new PrimerFragment());

            SegundoFragment segundoFragment = new SegundoFragment();
            if (entrenamientoSeleccionado != null) {
                Bundle bundle = new Bundle();
                bundle.putSerializable("entrenamiento", entrenamientoSeleccionado);
                segundoFragment.setArguments(bundle);
            }
            transaction.replace(R.id.fragmentContainerRight, segundoFragment);
            transaction.commit();
        } else {
            // Modo portrait
            if (savedInstanceState != null) {
                // Si venimos de una rotación, limpiar el stack y mostrar solo PrimerFragment
                getSupportFragmentManager().popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);

                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                transaction.replace(R.id.fragmentContainer, new PrimerFragment());
                transaction.commit();
            } else {
                // Primera vez: cargar solo PrimerFragment
                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                transaction.replace(R.id.fragmentContainer, new PrimerFragment());
                transaction.commit();
            }
        }

        // Configurar el botón del header para añadir entrenamientos
        Button buttonHeader = findViewById(R.id.buttonHeader);
        buttonHeader.setOnClickListener(v -> {
            mostrarDialogoAgregarEntrenamiento();
        });
    }

    // Método para mostrar el diálogo de añadir nuevo entrenamiento
    public void mostrarDialogoAgregarEntrenamiento() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Añadir Nuevo Entrenamiento");

        // Crear un LinearLayout para contener los campos
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        // Crear campos de entrada
        final android.widget.EditText inputNombre = new android.widget.EditText(this);
        inputNombre.setHint("Nombre del entrenamiento");

        final android.widget.EditText inputDescripcion = new android.widget.EditText(this);
        inputDescripcion.setHint("Descripción");
        inputDescripcion.setMinLines(3);

        final android.widget.EditText inputDuracion = new android.widget.EditText(this);
        inputDuracion.setHint("Duración (ej: 45 minutos)");

        layout.addView(inputNombre);
        layout.addView(inputDescripcion);
        layout.addView(inputDuracion);

        builder.setView(layout);

        builder.setPositiveButton("Añadir", (dialog, which) -> {
            String nombre = inputNombre.getText().toString().trim();
            String descripcion = inputDescripcion.getText().toString().trim();
            String duracion = inputDuracion.getText().toString().trim();

            if (nombre.isEmpty() || descripcion.isEmpty() || duracion.isEmpty()) {
                android.widget.Toast.makeText(this, "Por favor, completa todos los campos", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            // Crear nuevo entrenamiento con un icono aleatorio
            int[] iconos = {
                android.R.drawable.ic_dialog_info,
                android.R.drawable.ic_dialog_alert,
                android.R.drawable.ic_menu_compass,
                android.R.drawable.ic_menu_rotate,
                android.R.drawable.ic_menu_add,
                android.R.drawable.ic_menu_agenda
            };
            int iconoAleatorio = iconos[(int) (Math.random() * iconos.length)];

            Entrenamiento nuevoEntrenamiento = new Entrenamiento(iconoAleatorio, nombre, descripcion, duracion);
            agregarEntrenamiento(nuevoEntrenamiento);
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    // Método público para añadir entrenamientos
    public void agregarEntrenamiento(Entrenamiento entrenamiento) {
        entrenamientos.add(entrenamiento);
        notificarActualizacionLista();
        android.widget.Toast.makeText(this, "Entrenamiento añadido: " + entrenamiento.getNombre(), android.widget.Toast.LENGTH_SHORT).show();
    }

    // Método para notificar a los fragments que actualicen su adaptador
    private void notificarActualizacionLista() {
        if (isDualPane) {
            // En modo landscape, actualizar el fragment izquierdo
            Fragment leftFragment = getSupportFragmentManager().findFragmentById(R.id.fragmentContainerLeft);
            if (leftFragment instanceof PrimerFragment) {
                ((PrimerFragment) leftFragment).actualizarLista();
            }
        } else {
            // En modo portrait, actualizar el fragment actual si es PrimerFragment
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
            if (currentFragment instanceof PrimerFragment) {
                ((PrimerFragment) currentFragment).actualizarLista();
            }
        }
    }
    // Guardar el estado de la actividad
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // Guardar la lista de entrenamientos y el entrenamiento seleccionado
        outState.putSerializable(KEY_ENTRENAMIENTOS, (ArrayList<Entrenamiento>) entrenamientos);
        if (entrenamientoSeleccionado != null) {
            outState.putSerializable(KEY_SELECTED_ENTRENAMIENTO, entrenamientoSeleccionado);
        }
    }

    private void inicializarEntrenamientos() {
        // ...existing code...
        entrenamientos.add(new Entrenamiento(
                android.R.drawable.ic_dialog_info,
                "Cardio",
                "Entrenamiento cardiovascular diseñado para mejorar la resistencia aeróbica, quemar calorías y fortalecer el corazón. Incluye ejercicios como correr, ciclismo y natación.",
                "45 minutos"
        ));
        entrenamientos.add(new Entrenamiento(
                android.R.drawable.ic_dialog_alert,
                "Fuerza",
                "Rutina de entrenamiento con pesas y resistencia para desarrollar masa muscular, aumentar la fuerza y mejorar el metabolismo. Incluye ejercicios compuestos y aislados.",
                "60 minutos"
        ));
        entrenamientos.add(new Entrenamiento(
                android.R.drawable.ic_menu_compass,
                "Resistencia",
                "Entrenamiento de alta intensidad enfocado en mejorar la capacidad muscular y cardiovascular para mantener esfuerzos prolongados. Combina ejercicios aeróbicos y anaeróbicos.",
                "50 minutos"
        ));
        entrenamientos.add(new Entrenamiento(
                android.R.drawable.ic_menu_rotate,
                "Flexibilidad",
                "Sesión de estiramientos y yoga para mejorar el rango de movimiento, prevenir lesiones y reducir tensión muscular. Incluye técnicas de respiración y relajación.",
                "30 minutos"
        ));
    }

    public List<Entrenamiento> getEntrenamientos() {
        return entrenamientos;
    }

    public boolean isDualPane() {
        return isDualPane;
    }

    public Entrenamiento getEntrenamientoSeleccionado() {
        return entrenamientoSeleccionado;
    }

    public void setEntrenamientoSeleccionado(Entrenamiento entrenamiento) {
        this.entrenamientoSeleccionado = entrenamiento;
    }
}