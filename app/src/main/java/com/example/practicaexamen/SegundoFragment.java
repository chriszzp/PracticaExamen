package com.example.practicaexamen;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class SegundoFragment extends Fragment {

    private ImageView imageViewDetalleIcono;
    private TextView textViewDetalleNombre;
    private TextView textViewDetalleDuracion;
    private TextView textViewDetalleDescripcion;
    private Button buttonVolver;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_segundo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Inicializar vistas
        imageViewDetalleIcono = view.findViewById(R.id.imageViewDetalleIcono);
        textViewDetalleNombre = view.findViewById(R.id.textViewDetalleNombre);
        textViewDetalleDuracion = view.findViewById(R.id.textViewDetalleDuracion);
        textViewDetalleDescripcion = view.findViewById(R.id.textViewDetalleDescripcion);
        buttonVolver = view.findViewById(R.id.buttonVolver);

        // Verificar si estamos en modo dual pane
        MainActivity mainActivity = (MainActivity) requireActivity();
        boolean isDualPane = mainActivity.isDualPane();

        // Ocultar botón volver en modo landscape (dual pane)
        if (isDualPane) {
            buttonVolver.setVisibility(View.GONE);
        } else {
            buttonVolver.setVisibility(View.VISIBLE);
            // Botón para volver al primer fragment
            buttonVolver.setOnClickListener(v -> {
                getParentFragmentManager().popBackStack();
            });
        }

        // Obtener datos del entrenamiento desde el bundle
        if (getArguments() != null) {
            Entrenamiento entrenamiento = (Entrenamiento) getArguments().getSerializable("entrenamiento");

            if (entrenamiento != null) {
                // Mostrar la información del entrenamiento
                imageViewDetalleIcono.setImageResource(entrenamiento.getIcono());
                textViewDetalleNombre.setText(entrenamiento.getNombre());
                textViewDetalleDuracion.setText(entrenamiento.getDuracion());
                textViewDetalleDescripcion.setText(entrenamiento.getDescripcion());
            }
        } else if (isDualPane) {
            // Si estamos en modo dual pane y no hay datos, mostrar mensaje
            textViewDetalleNombre.setText("Selecciona un entrenamiento");
            textViewDetalleDescripcion.setText("Pulsa en un entrenamiento de la lista para ver sus detalles");
            textViewDetalleDuracion.setText("");
            imageViewDetalleIcono.setImageResource(android.R.drawable.ic_menu_info_details);
        }
    }
}

