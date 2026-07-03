package com.catalogo.legacy.ui.lista;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.catalogo.legacy.data.model.Pelicula;
import com.catalogo.legacy.databinding.ItemPeliculaBinding;

import java.util.Locale;

public class PeliculaAdapter extends ListAdapter<Pelicula, PeliculaAdapter.PeliculaViewHolder> {

    public interface OnPeliculaClick {
        void onClick(Pelicula pelicula);
    }

    private final OnPeliculaClick listener;

    public PeliculaAdapter(OnPeliculaClick listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Pelicula> DIFF = new DiffUtil.ItemCallback<Pelicula>() {
        @Override
        public boolean areItemsTheSame(@NonNull Pelicula a, @NonNull Pelicula b) {
            return a.id == b.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Pelicula a, @NonNull Pelicula b) {
            return a.titulo.equals(b.titulo)
                    && (a.rating == null ? b.rating == null : a.rating.equals(b.rating));
        }
    };

    @NonNull
    @Override
    public PeliculaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPeliculaBinding binding = ItemPeliculaBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PeliculaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PeliculaViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class PeliculaViewHolder extends RecyclerView.ViewHolder {
        private final ItemPeliculaBinding binding;

        PeliculaViewHolder(ItemPeliculaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Pelicula pelicula) {
            binding.textTitulo.setText(pelicula.titulo);

            StringBuilder subtitulo = new StringBuilder();
            if (pelicula.director != null) subtitulo.append(pelicula.director);
            if (pelicula.anio != null) {
                if (subtitulo.length() > 0) subtitulo.append(" · ");
                subtitulo.append(pelicula.anio);
            }
            binding.textSubtitulo.setText(subtitulo.toString());
            binding.textGenero.setText(pelicula.genero != null ? pelicula.genero : "");
            binding.textRating.setText(pelicula.rating != null
                    ? String.format(Locale.getDefault(), "★ %.1f", pelicula.rating)
                    : "★ —");

            Glide.with(binding.imgPoster.getContext())
                    .load(pelicula.posterUrl)
                    .into(binding.imgPoster);

            binding.getRoot().setOnClickListener(v -> listener.onClick(pelicula));
        }
    }
}
