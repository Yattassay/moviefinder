package ml.univ.moviefinder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

import ml.univ.moviefinder.data.AppDatabase;
import ml.univ.moviefinder.data.FavoriteDao;
import ml.univ.moviefinder.data.MovieRepository;
import ml.univ.moviefinder.databinding.ActivityDetailBinding;
import ml.univ.moviefinder.model.Movie;

public class DetailActivity extends AppCompatActivity {

    // 4.5 : seul l'identifiant IMDb est transmis, le reste vient de l'API
    public static final String EXTRA_IMDB_ID = "extra_imdb_id";

    private ActivityDetailBinding binding;
    private String imdbId;
    private String title;
    private final MovieRepository repository = new MovieRepository();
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
        repository.detail(imdbId, new MovieRepository.ResultCallback<Movie>() {
            @Override
            public void onSuccess(Movie movie) {
                showMovie(movie);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(DetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });

        // 4.6 : bouton favori branché sur Room ; le libellé suit countById
        dao = AppDatabase.get(this).favoriteDao();
        dao.countById(imdbId).observe(this, count -> {
            isFavorite = count != null && count > 0;
            binding.btnFavorite.setText(isFavorite
                    ? R.string.btn_remove_favorite
                    : R.string.btn_add_favorite);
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
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, title));
            startActivity(Intent.createChooser(share, getString(R.string.btn_share)));
        });
    }

    // 4.5 : remplit l'écran avec le film reçu de l'API
    private void showMovie(Movie movie) {
        this.movie = movie;
        title = movie.getTitle();
        binding.tvDetailTitle.setText(orNotAvailable(movie.getTitle()));
        binding.tvDetailYear.setText(orNotAvailable(movie.getYear()));
        binding.tvGenre.setText(getString(R.string.label_genre, orNotAvailable(movie.genre)));
        binding.tvDirector.setText(getString(R.string.label_director, orNotAvailable(movie.director)));
        binding.tvRuntime.setText(getString(R.string.label_runtime, orNotAvailable(movie.runtime)));
        binding.tvRating.setText(getString(R.string.label_rating, orNotAvailable(movie.imdbRating)));
        binding.tvPlot.setText(orNotAvailable(movie.plot));

        String poster = movie.getPoster();
        if (poster == null || poster.equals("N/A")) {
            binding.ivDetailPoster.setImageResource(R.drawable.ic_movie_placeholder);
        } else {
            Glide.with(binding.ivDetailPoster)
                    .load(poster)
                    .placeholder(R.drawable.ic_movie_placeholder)
                    .error(R.drawable.ic_movie_placeholder)
                    .into(binding.ivDetailPoster);
        }
    }

    // 4.5 : OMDb renvoie "N/A" pour une valeur absente, on affiche « Non renseigné »
    private String orNotAvailable(String value) {
        if (value == null || value.isEmpty() || value.equals("N/A")) {
            return getString(R.string.not_available);
        }
        return value;
    }
}
