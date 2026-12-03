package ml.univ.moviefinder.network;

import ml.univ.moviefinder.model.OmdbResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

// Exercice : description des requêtes OMDb (Retrofit génère l'implémentation)
public interface OmdbApi {

    // https://www.omdbapi.com/?apikey=...&t=Avengers
    @GET("/")
    Call<OmdbResponse> byTitle(@Query("apikey") String apiKey,
                               @Query("t") String title);
}
