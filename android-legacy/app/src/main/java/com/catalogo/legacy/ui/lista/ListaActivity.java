package com.catalogo.legacy.ui.lista;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.catalogo.legacy.databinding.ActivityListaBinding;
import com.catalogo.legacy.ui.detalle.DetalleActivity;
import com.catalogo.legacy.ui.formulario.FormularioActivity;

public class ListaActivity extends AppCompatActivity {

    private ActivityListaBinding binding;
    private ListaViewModel viewModel;
    private PeliculaAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityListaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setTitle("🎬 Catálogo (XML)");

        viewModel = new ViewModelProvider(this).get(ListaViewModel.class);

        adapter = new PeliculaAdapter(pelicula -> {
            Intent intent = new Intent(this, DetalleActivity.class);
            intent.putExtra(DetalleActivity.EXTRA_ID, pelicula.id);
            startActivity(intent);
        });
        binding.recyclerPeliculas.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerPeliculas.setAdapter(adapter);

        binding.fabAgregar.setOnClickListener(v ->
                startActivity(new Intent(this, FormularioActivity.class)));

        binding.editBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.cargar(s.toString());
            }
        });

        observarViewModel();
    }

    private void observarViewModel() {
        viewModel.getPeliculas().observe(this, peliculas -> {
            adapter.submitList(peliculas);
            boolean vacio = peliculas == null || peliculas.isEmpty();
            binding.textEstado.setText("No hay películas que coincidan.");
            binding.textEstado.setVisibility(vacio ? View.VISIBLE : View.GONE);
        });

        viewModel.getCargando().observe(this, cargando ->
                binding.progress.setVisibility(cargando ? View.VISIBLE : View.GONE));

        viewModel.getError().observe(this, error -> {
            if (error != null) {
                binding.textEstado.setText(error);
                binding.textEstado.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recarga al volver (p. ej. tras crear/editar/eliminar).
        viewModel.cargar(binding.editBuscar.getText().toString());
    }
}
