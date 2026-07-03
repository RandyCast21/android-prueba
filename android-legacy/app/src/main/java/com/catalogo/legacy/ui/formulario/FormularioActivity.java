package com.catalogo.legacy.ui.formulario;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.catalogo.legacy.data.model.Genero;
import com.catalogo.legacy.data.model.Pelicula;
import com.catalogo.legacy.data.remote.PeliculaRequest;
import com.catalogo.legacy.databinding.ActivityFormularioBinding;

import java.util.ArrayList;
import java.util.List;

public class FormularioActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "extra_id";

    private ActivityFormularioBinding binding;
    private FormularioViewModel viewModel;

    private long peliculaId = -1;
    private final List<Genero> generos = new ArrayList<>();
    private Long generoSeleccionadoId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFormularioBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        peliculaId = getIntent().getLongExtra(EXTRA_ID, -1);
        setTitle(peliculaId > 0 ? "Editar película" : "Nueva película");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        viewModel = new ViewModelProvider(this).get(FormularioViewModel.class);

        binding.dropdownGenero.setOnItemClickListener((parent, view, position, id) ->
                generoSeleccionadoId = generos.get(position).id);

        binding.btnGuardar.setOnClickListener(v -> guardar());

        observarViewModel();
        viewModel.cargarInicial(peliculaId);
    }

    private void observarViewModel() {
        viewModel.getGeneros().observe(this, lista -> {
            generos.clear();
            if (lista != null) generos.addAll(lista);
            ArrayAdapter<Genero> adapter = new ArrayAdapter<>(
                    this, android.R.layout.simple_list_item_1, generos);
            binding.dropdownGenero.setAdapter(adapter);
        });

        viewModel.getPeliculaExistente().observe(this, this::prefill);

        viewModel.getGuardando().observe(this, guardando -> {
            binding.progress.setVisibility(guardando ? View.VISIBLE : View.GONE);
            binding.btnGuardar.setEnabled(!guardando);
        });

        viewModel.getGuardado().observe(this, guardado -> {
            if (Boolean.TRUE.equals(guardado)) {
                Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        viewModel.getError().observe(this, error -> {
            if (error != null) Toast.makeText(this, error, Toast.LENGTH_LONG).show();
        });
    }

    private void prefill(Pelicula p) {
        if (p == null) {
            return;
        }
        binding.editTitulo.setText(p.titulo);
        binding.editDirector.setText(p.director);
        binding.editAnio.setText(p.anio != null ? String.valueOf(p.anio) : "");
        binding.editRating.setText(p.rating != null ? String.valueOf(p.rating) : "");
        binding.editDuracion.setText(p.duracionMin != null ? String.valueOf(p.duracionMin) : "");
        binding.editPosterUrl.setText(p.posterUrl);
        binding.editSinopsis.setText(p.sinopsis);
        binding.dropdownGenero.setText(p.genero, false);
        generoSeleccionadoId = p.generoId;
    }

    private void guardar() {
        String titulo = texto(binding.editTitulo.getText());
        if (titulo.isEmpty()) {
            Toast.makeText(this, "El título es obligatorio", Toast.LENGTH_SHORT).show();
            return;
        }
        if (generoSeleccionadoId == null) {
            Toast.makeText(this, "Selecciona un género", Toast.LENGTH_SHORT).show();
            return;
        }

        PeliculaRequest req = new PeliculaRequest();
        req.titulo = titulo;
        req.director = nullSiVacio(texto(binding.editDirector.getText()));
        req.anio = parseEntero(texto(binding.editAnio.getText()));
        req.generoId = generoSeleccionadoId;
        req.sinopsis = nullSiVacio(texto(binding.editSinopsis.getText()));
        req.rating = parseDecimal(texto(binding.editRating.getText()));
        req.posterUrl = nullSiVacio(texto(binding.editPosterUrl.getText()));
        req.duracionMin = parseEntero(texto(binding.editDuracion.getText()));

        viewModel.guardar(peliculaId, req);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // ---- utilidades ----

    private String texto(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    private String nullSiVacio(String s) {
        return s.isEmpty() ? null : s;
    }

    private Integer parseEntero(String s) {
        try {
            return s.isEmpty() ? null : Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double parseDecimal(String s) {
        try {
            return s.isEmpty() ? null : Double.parseDouble(s.replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
