package ml.univ.moviefinder;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import ml.univ.moviefinder.adapter.MovieAdapter;
import ml.univ.moviefinder.databinding.ActivityMainBinding;
import ml.univ.moviefinder.viewmodel.MoviesViewModel;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MovieFinder";

    private ActivityMainBinding binding;
    private MovieAdapter adapter;
    private MoviesViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate");
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // NOUVEAU 3.4 : la Toolbar devient la barre d'action de l'écran
        setSupportActionBar(binding.toolbar);

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // 3.3 : clic sur un film -> écran de détail
        adapter = new MovieAdapter(movie -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_IMDB_ID, movie.getImdbId());
            intent.putExtra(DetailActivity.EXTRA_TITLE, movie.getTitle());
            intent.putExtra(DetailActivity.EXTRA_YEAR, movie.getYear());
            startActivity(intent);
        });
        binding.rvMovies.setLayoutManager(
                new GridLayoutManager(this, getResources().getInteger(R.integer.span_count)));
        binding.rvMovies.setAdapter(adapter);

        // 3.2 : la liste vient du ViewModel
        viewModel = new ViewModelProvider(this).get(MoviesViewModel.class);
        viewModel.getMovies().observe(this, list -> {
            adapter.setMovies(list);
            binding.tvMessage.setText(list.isEmpty()
                    ? getString(R.string.msg_no_result)
                    : getString(R.string.msg_welcome));
        });

        binding.btnSearch.setOnClickListener(v -> onSearchClicked());
    }

    private void onSearchClicked() {
        String query = binding.etQuery.getText().toString().trim();
        Log.d(TAG, "Recherche : " + query);
        viewModel.search(query);
    }

    // NOUVEAU 3.4 : Android appelle cette méthode pour construire le menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    // NOUVEAU 3.4 : Android appelle cette méthode quand on touche un élément du menu
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_favorites) {
            startActivity(new Intent(this, FavoritesActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // 3.1 : cycle de vie
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }
}