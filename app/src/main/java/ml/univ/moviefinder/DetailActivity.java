package ml.univ.moviefinder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;

import ml.univ.moviefinder.data.AppDatabase;
import ml.univ.moviefinder.data.FavoriteDao;
import ml.univ.moviefinder.databinding.ActivityDetailBinding;
import ml.univ.moviefinder.model.Movie;
import ml.univ.moviefinder.viewmodel.DetailViewModel;

import static ml.univ.moviefinder.util.MovieFormatter.hasPoster;
import static ml.univ.moviefinder.util.MovieFormatter.valueOrDefault;

public class DetailActivity extends AppCompatActivity {

    // 4.5 : seul l'identifiant IMDb est transmis, le reste vient de l'API
    public static final String EXTRA_IMDB_ID = "extra_imdb_id";

    private ActivityDetailBinding binding;
    private String imdbId;
    private String title;
    // 4.6 : favoris stockés avec Room
    private FavoriteDao dao;
    private Movie movie;          // film reçu de l'API (null tant qu'il n'est pas chargé)
    private boolean isFavorite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // On lit l'identifiant reçu dans l'Intent
        imdbId = getIntent().getStringExtra(EXTRA_IMDB_ID);

        // 4.5 : détail depuis l'API (i=<imdbID>)
        // 5.3 : chargé par DetailViewModel, qui survit à la rotation ; l'erreur reste affichée à l'écran
        DetailViewModel viewModel = new ViewModelProvider(this).get(DetailViewModel.class);
        viewModel.getMovie().observe(this, this::showMovie);
        viewModel.getError().observe(this, msg -> {
            binding.tvDetailError.setText(msg);
            binding.tvDetailError.setVisibility(msg != null ? View.VISIBLE : View.GONE);
        });
        viewModel.load(imdbId);

        // 4.6 : bouton favori branché sur Room ; le libellé suit countById
        dao = AppDatabase.get(this).favoriteDao();
        dao.countById(imdbId).observe(this, count -> {
            isFavorite = count != null && count > 0;
            binding.btnFavorite.setText(isFavorite
                    ? R.string.btn_remove_favorite
                    : R.string.btn_add_favorite);
            updateButtons();
        });
        binding.btnFavorite.setOnClickListener(v -> {
            if (isFavorite) {
                // la suppression ne se sert que de la clé primaire (imdbId)
                Movie toDelete = movie != null ? movie : new Movie(imdbId, null, null, null);
                AppDatabase.IO.execute(() -> dao.delete(toDelete));
            } else if (movie != null) {
                // on enregistre le film reçu de l'API
                Movie toInsert = movie;
                AppDatabase.IO.execute(() -> dao.insert(toInsert));
            }
        });

        // 3.6 : Intent implicite, le système propose les applications de partage
        binding.btnShare.setOnClickListener(v -> {
            if (movie == null) return; // 5.3 : jamais « Je te conseille : null »
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, title));
            startActivity(Intent.createChooser(share, getString(R.string.btn_share)));
        });
        updateButtons();
    }

    // 5.3 : tant que le film n'est pas chargé (ex. hors ligne, film non favori), on ne peut
    // ni le partager ni l'ajouter aux favoris ; le retrait d'un favori reste toujours possible
    private void updateButtons() {
        binding.btnShare.setEnabled(movie != null);
        binding.btnFavorite.setEnabled(movie != null || isFavorite);
    }

    // 4.5 : remplit l'écran avec le film reçu de l'API
    // 5.1 : les champs absents passent par MovieFormatter.valueOrDefault
    private void showMovie(Movie movie) {
        this.movie = movie;
        title = movie.getTitle();
        updateButtons();
        binding.tvDetailTitle.setText(valueOrDefault(movie.getTitle()));
        binding.tvDetailYear.setText(valueOrDefault(movie.getYear()));
        binding.tvGenre.setText(getString(R.string.label_genre, valueOrDefault(movie.genre)));
        binding.tvDirector.setText(getString(R.string.label_director, valueOrDefault(movie.director)));
        binding.tvRuntime.setText(getString(R.string.label_runtime, valueOrDefault(movie.runtime)));
        binding.tvRating.setText(getString(R.string.label_rating, valueOrDefault(movie.imdbRating)));
        binding.tvPlot.setText(valueOrDefault(movie.plot));

        String poster = movie.getPoster();
        // 5.1 : test de l'affiche délégué à MovieFormatter
        if (!hasPoster(poster)) {
            binding.ivDetailPoster.setImageResource(R.drawable.ic_movie_placeholder);
        } else {
            Glide.with(binding.ivDetailPoster)
                    .load(poster)
                    .placeholder(R.drawable.ic_movie_placeholder)
                    .error(R.drawable.ic_movie_placeholder)
                    .into(binding.ivDetailPoster);
        }
    }
}
