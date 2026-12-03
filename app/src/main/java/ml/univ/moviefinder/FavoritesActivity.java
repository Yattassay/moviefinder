package ml.univ.moviefinder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import ml.univ.moviefinder.adapter.MovieAdapter;
import ml.univ.moviefinder.data.FavoritesStore;
import ml.univ.moviefinder.databinding.ActivityFavoritesBinding;
import ml.univ.moviefinder.model.FakeData;
import ml.univ.moviefinder.model.Movie;

public class FavoritesActivity extends AppCompatActivity {

    // ViewBinding : classe générée à partir de activity_favorites.xml
    private ActivityFavoritesBinding binding;
    private MovieAdapter adapter;
    private FavoritesStore store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityFavoritesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // 3.5 : même MovieAdapter que l'écran principal (clic -> détail)
        adapter = new MovieAdapter(movie -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_IMDB_ID, movie.getImdbId());
            intent.putExtra(DetailActivity.EXTRA_TITLE, movie.getTitle());
            intent.putExtra(DetailActivity.EXTRA_YEAR, movie.getYear());
            startActivity(intent);
        });
        binding.rvFavorites.setLayoutManager(
                new GridLayoutManager(this, getResources().getInteger(R.integer.span_count)));
        binding.rvFavorites.setAdapter(adapter);

        store = new FavoritesStore(this);
    }

    // 3.5 : chargement dans onResume pour mettre à jour la liste au retour du détail
    @Override
    protected void onResume() {
        super.onResume();
        Set<String> ids = store.getAll();
        List<Movie> favorites = new ArrayList<>();
        for (Movie m : FakeData.movies()) {
            if (ids.contains(m.getImdbId())) favorites.add(m);
        }
        adapter.setMovies(favorites);
        binding.tvEmpty.setVisibility(favorites.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
