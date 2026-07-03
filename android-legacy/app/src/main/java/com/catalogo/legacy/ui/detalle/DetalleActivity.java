package com.catalogo.legacy.ui.detalle;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.catalogo.legacy.data.model.Pelicula;
import com.catalogo.legacy.databinding.ActivityDetalleBinding;
import com.catalogo.legacy.ui.formulario.FormularioActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DetalleActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "extra_id";

    private ActivityDetalleBinding binding;
    private DetalleViewModel viewModel;
    private long peliculaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetalleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setTitle("Detalle");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        peliculaId = getIntent().getLongExtra(EXTRA_ID, -1);
        viewModel = new ViewModelProvider(this).get(DetalleViewModel.class);

        viewModel.getPelicula().observe(this, this::mostrar);
        viewModel.getCargando().observe(this, cargando ->
                binding.progress.setVisibility(cargando ? View.VISIBLE : View.GONE));
        viewModel.getError().observe(this, error -> {
            if (error != null) {
                binding.textError.setText(error);
                binding.textError.setVisibility(View.VISIBLE);
            }
        });
        viewModel.getEliminada().observe(this, eliminada -> {
            if (Boolean.TRUE.equals(eliminada)) {
                Toast.makeText(this, "Película eliminada", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void mostrar(Pelicula pelicula) {
        if (pelicula == null) {
            return;
        }
        binding.scrollContenido.setVisibility(View.VISIBLE);
        binding.textError.setVisibility(View.GONE);

        binding.textTitulo.setText(pelicula.titulo);

        List<String> meta = new ArrayList<>();
        if (pelicula.director != null) meta.add("Dirigida por " + pelicula.director);
        if (pelicula.anio != null) meta.add("Año " + pelicula.anio);
        if (pelicula.duracionMin != null) meta.add(pelicula.duracionMin + " min");
        binding.textMeta.setText(String.join("  ·  ", meta));

        binding.textRating.setText(pelicula.rating != null
                ? String.format(Locale.getDefault(), "★ %.1f / 10", pelicula.rating)
                : "Sin rating");

        binding.textSinopsis.setText(pelicula.sinopsis != null ? pelicula.sinopsis : "");

        Glide.with(this).load(pelicula.posterUrl).into(binding.imgPoster);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(com.catalogo.legacy.R.menu.menu_detalle, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == com.catalogo.legacy.R.id.accion_editar) {
            Intent intent = new Intent(this, FormularioActivity.class);
            intent.putExtra(FormularioActivity.EXTRA_ID, peliculaId);
            startActivity(intent);
            return true;
        } else if (id == com.catalogo.legacy.R.id.accion_eliminar) {
            confirmarEliminacion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmarEliminacion() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar película")
                .setMessage("¿Seguro que deseas eliminar esta película?")
                .setPositiveButton("Eliminar", (d, w) -> viewModel.eliminar(peliculaId))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.cargar(peliculaId);
    }
}
