package ml.univ.moviefinder.data;

import java.util.List;
import ml.univ.moviefinder.BuildConfig;
import ml.univ.moviefinder.model.Movie;
import ml.univ.moviefinder.model.SearchResponse;
import ml.univ.moviefinder.network.ApiClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// 4.4 : le repository isole l'accès aux données, le ViewModel ne connaît pas Retrofit
public class MovieRepository {

    public interface ResultCallback<T> {
        void onSuccess(T data);
        void onError(String message);
    }

    public void search(String query, ResultCallback<List<Movie>> cb) {
        ApiClient.get().search(BuildConfig.OMDB_API_KEY, query, 1)
                .enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(Call<SearchResponse> call,
                                   Response<SearchResponse> response) {
                if (response.code() == 401) {
                    cb.onError("Clé API invalide ou non activée");
                    return;
                }
                SearchResponse body = response.body();
                if (!response.isSuccessful() || body == null) {
                    cb.onError("Erreur serveur (" + response.code() + ")");
                } else if ("True".equals(body.response) && body.results != null) {
                    cb.onSuccess(body.results);
                } else {
                    cb.onError(body.error != null ? body.error : "Réponse inattendue");
                }
            }

            @Override
            public void onFailure(Call<SearchResponse> call, Throwable t) {
                cb.onError("Connexion impossible. Vérifiez votre réseau.");
            }
        });
    }

    public void detail(String imdbId, ResultCallback<Movie> cb) {
        ApiClient.get().detail(BuildConfig.OMDB_API_KEY, imdbId, "short")
                .enqueue(new Callback<Movie>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                Movie m = response.body();
                if (response.isSuccessful() && m != null && !m.getImdbId().isEmpty()) {
                    cb.onSuccess(m);
                } else {
                    cb.onError("Film introuvable");
                }
            }

            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                cb.onError("Connexion impossible. Vérifiez votre réseau.");
            }
        });
    }
}
