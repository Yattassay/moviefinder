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

import ml.univ.moviefinder.adapter.MovieAdapter;
import ml.univ.moviefinder.data.AppDatabase;
import ml.univ.moviefinder.databinding.ActivityFavoritesBinding;

public class FavoritesActivity extends AppCompatActivity {

    // ViewBinding : classe générée à partir de activity_favorites.xml
    private ActivityFavoritesBinding binding;
    private MovieAdapter adapter;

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
            startActivity(intent);
        });
        binding.rvFavorites.setLayoutManager(
                new GridLayoutManager(this, getResources().getInteger(R.integer.span_count)));
        binding.rvFavorites.setAdapter(adapter);

        // 4.6 : la liste vient de Room et se met à jour à chaque changement de la table
        // (le chargement dans onResume n'est plus nécessaire)
        AppDatabase.get(this).favoriteDao().getAll().observe(this, list -> {
            adapter.setMovies(list);
            binding.tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
