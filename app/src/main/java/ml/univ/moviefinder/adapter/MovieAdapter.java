package ml.univ.moviefinder.adapter;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;
import ml.univ.moviefinder.R;
import ml.univ.moviefinder.databinding.ItemMovieBinding;
import ml.univ.moviefinder.model.Movie;
import ml.univ.moviefinder.util.MovieFormatter;
public class MovieAdapter
        extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {
    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
    }
    private final List<Movie> movies = new ArrayList<>();
    private final OnMovieClickListener listener;
    public MovieAdapter(OnMovieClickListener listener) {
        this.listener = listener;
    }
    public void setMovies(List<Movie> newMovies) {
        movies.clear();
        movies.addAll(newMovies);
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMovieBinding b = ItemMovieBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MovieViewHolder(b);
    }
    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        holder.bind(movies.get(position));
    }
    @Override
    public int getItemCount() {
        return movies.size();
    }
    class MovieViewHolder extends RecyclerView.ViewHolder {
        private final ItemMovieBinding b;
        MovieViewHolder(ItemMovieBinding b) {
            super(b.getRoot());
            this.b = b;
        }
        void bind(Movie movie) {
            b.tvTitle.setText(movie.getTitle());
            b.tvYear.setText(movie.getYear());
            // 4.5 : affiche chargée par Glide (OMDb renvoie "N/A" s'il n'y en a pas)
            // 5.3 : même test que le détail (MovieFormatter.hasPoster), une chaîne vide n'est plus envoyée à Glide
            String poster = movie.getPoster();
            if (!MovieFormatter.hasPoster(poster)) {
                b.ivPoster.setImageResource(R.drawable.ic_movie_placeholder);
            } else {
                Glide.with(b.ivPoster)
                        .load(poster)
                        .placeholder(R.drawable.ic_movie_placeholder)
                        .error(R.drawable.ic_movie_placeholder)
                        .into(b.ivPoster);
            }
            b.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onMovieClick(movie);
            });
        }
    }
}