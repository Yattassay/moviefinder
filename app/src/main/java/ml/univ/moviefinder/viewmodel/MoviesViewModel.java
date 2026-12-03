package ml.univ.moviefinder.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.ArrayList;
import java.util.List;
import ml.univ.moviefinder.data.MovieRepository;
import ml.univ.moviefinder.model.Movie;

// 4.4 : le ViewModel expose la liste, l'état de chargement et l'erreur
public class MoviesViewModel extends ViewModel {
    private final MovieRepository repository = new MovieRepository();
    private final MutableLiveData<List<Movie>> movies = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public LiveData<List<Movie>> getMovies() { return movies; }
    public LiveData<Boolean> getLoading()  { return loading; }
    public LiveData<String> getError()     { return error; }

    public void search(String query) {
        if (query.isEmpty()) return;
        loading.setValue(true);
        error.setValue(null);
        repository.search(query, new MovieRepository.ResultCallback<List<Movie>>() {
            @Override public void onSuccess(List<Movie> data) {
                loading.setValue(false);
                movies.setValue(data);
            }
            @Override public void onError(String message) {
                loading.setValue(false);
                movies.setValue(new ArrayList<>());
                error.setValue(message);
            }
        });
    }
}
