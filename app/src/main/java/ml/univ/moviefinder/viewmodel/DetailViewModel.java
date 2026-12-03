package ml.univ.moviefinder.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import ml.univ.moviefinder.data.AppDatabase;
import ml.univ.moviefinder.data.FavoriteDao;
import ml.univ.moviefinder.data.MovieRepository;
import ml.univ.moviefinder.model.Movie;

// 5.3 : le détail survit à la rotation (plus de nouvel appel réseau à chaque recréation)
public class DetailViewModel extends AndroidViewModel {
    private final MovieRepository repository = new MovieRepository();
    private final FavoriteDao dao;
    private final MutableLiveData<Movie> movie = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private boolean requested;

    public DetailViewModel(@NonNull Application application) {
        super(application);
        dao = AppDatabase.get(application).favoriteDao();
    }

    public LiveData<Movie> getMovie() { return movie; }
    public LiveData<String> getError() { return error; }

    public void load(String imdbId) {
        if (requested) return; // déjà chargé (ou en cours) avant la rotation
        requested = true;
        repository.detail(imdbId, new MovieRepository.ResultCallback<Movie>() {
            @Override public void onSuccess(Movie data) {
                movie.setValue(data);
            }
            @Override public void onError(String message) {
                // 5.3 : hors connexion, on se rabat sur la copie du favori stockée dans Room
                AppDatabase.IO.execute(() -> {
                    Movie local = dao.findById(imdbId);
                    if (local != null) {
                        movie.postValue(local);
                    } else {
                        error.postValue(message);
                    }
                });
            }
        });
    }
}
