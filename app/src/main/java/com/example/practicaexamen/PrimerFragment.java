package com.example.practicaexamen;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

public class PrimerFragment extends Fragment {

    private ListView listViewEntrenamientos;
    private EntrenamientoAdapter adapter;
    private List<Entrenamiento> entrenamientos;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_primer, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        listViewEntrenamientos = view.findViewById(R.id.listViewEntrenamientos);

        // Obtener la lista de entrenamientos del MainActivity
        MainActivity mainActivity = (MainActivity) requireActivity();
        entrenamientos = mainActivity.getEntrenamientos();

        adapter = new EntrenamientoAdapter(requireContext(), entrenamientos);
        listViewEntrenamientos.setAdapter(adapter);

        // Click listener para navegar al detalle
        listViewEntrenamientos.setOnItemClickListener((parent, view1, position, id) -> {
            Entrenamiento entrenamientoSeleccionado = entrenamientos.get(position);

            mainActivity.setEntrenamientoSeleccionado(entrenamientoSeleccionado);

            // Crear bundle para pasar datos
            Bundle bundle = new Bundle();
            bundle.putSerializable("entrenamiento", entrenamientoSeleccionado);

            SegundoFragment segundoFragment = new SegundoFragment();
            segundoFragment.setArguments(bundle);

            if (mainActivity.isDualPane()) {
                // Modo landscape: actualizar panel derecho
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainerRight, segundoFragment)
                        .commit();
            } else {
                // Modo portrait: navegar con backstack
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, segundoFragment)
                        .addToBackStack(null)
                        .commit();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Actualizar el adaptador cuando el fragment vuelve a ser visible
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    // Método público para actualizar la lista desde el MainActivity
    public void actualizarLista() {
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
}
