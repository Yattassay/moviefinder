package ml.univ.moviefinder;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import ml.univ.moviefinder.adapter.MovieAdapter;
import ml.univ.moviefinder.databinding.ActivityMainBinding;
import ml.univ.moviefinder.model.OmdbResponse;
import ml.univ.moviefinder.network.ApiClient;
import ml.univ.moviefinder.viewmodel.MoviesViewModel;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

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
            startActivity(intent);
        });
        binding.rvMovies.setLayoutManager(
                new GridLayoutManager(this, getResources().getInteger(R.integer.span_count)));
        binding.rvMovies.setAdapter(adapter);

        // 3.2 : la liste vient du ViewModel
        viewModel = new ViewModelProvider(this).get(MoviesViewModel.class);
        // 4.4 : on observe la liste, le chargement et l'erreur
        viewModel.getMovies().observe(this, adapter::setMovies);
        viewModel.getLoading().observe(this, isLoading ->
                binding.progress.setVisibility(isLoading ? View.VISIBLE : View.GONE));
        viewModel.getError().observe(this, msg -> {
            binding.tvMessage.setText(msg != null ? msg : getString(R.string.msg_welcome));
        });

        binding.btnSearch.setOnClickListener(v -> onSearchClicked());

        // 5.3 : la touche « Rechercher » du clavier (imeOptions="actionSearch") lance aussi la recherche
        binding.etQuery.setOnEditorActionListener((v, actionId, event) -> {
            boolean enter = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (actionId == EditorInfo.IME_ACTION_SEARCH || enter) {
                onSearchClicked();
                return true;
            }
            return false;
        });

        // Exercice : appel OMDb au premier lancement seulement (pas à chaque rotation)
        if (savedInstanceState == null) {
            fetchAvengers();
        }
    }

    // Exercice : requête t=Avengers, résultat affiché dans Logcat (filtre tag:MovieFinder)
    private void fetchAvengers() {
        ApiClient.get().byTitle(BuildConfig.OMDB_API_KEY, "Avengers")
                .enqueue(new Callback<OmdbResponse>() {
                    @Override
                    public void onResponse(Call<OmdbResponse> call, Response<OmdbResponse> response) {
                        OmdbResponse body = response.body();
                        if (!response.isSuccessful() || body == null) {
                            Log.e(TAG, "OMDb : erreur HTTP " + response.code());
                        } else if ("True".equals(body.response)) {
                            Log.d(TAG, "OMDb : titre = " + body.titre);
                            Log.d(TAG, "OMDb : image = " + body.image);
                            Log.d(TAG, "OMDb : dateSortie = " + body.dateSortie);
                            Log.d(TAG, "OMDb : acteurs = " + body.acteurs);
                            Log.d(TAG, "OMDb : realisateur = " + body.realisateur);
                        } else {
                            Log.e(TAG, "OMDb : " + body.error);
                        }
                    }

                    @Override
                    public void onFailure(Call<OmdbResponse> call, Throwable t) {
                        Log.e(TAG, "OMDb : connexion impossible", t);
                    }
                });
    }

    private void onSearchClicked() {
        String query = binding.etQuery.getText().toString().trim();
        // 4.4 : contrôle du champ vide rétabli
        if (query.isEmpty()) {
            binding.etQuery.setError(getString(R.string.msg_empty));
            return;
        }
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