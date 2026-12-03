package ml.univ.moviefinder.network;

import ml.univ.moviefinder.model.Movie;
import ml.univ.moviefinder.model.OmdbResponse;
import ml.univ.moviefinder.model.SearchResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

// Description des requêtes OMDb (Retrofit génère l'implémentation)
public interface OmdbApi {

    // Exercice : https://www.omdbapi.com/?apikey=...&t=Avengers
    @GET("/")
    Call<OmdbResponse> byTitle(@Query("apikey") String apiKey,
                               @Query("t") String title);

    // 4.3 : recherche, https://www.omdbapi.com/?apikey=...&s=batman&page=1
    @GET("/")
    Call<SearchResponse> search(@Query("apikey") String apiKey,
                                @Query("s") String title,
                                @Query("page") int page);

    // 4.3 : détail, https://www.omdbapi.com/?apikey=...&i=tt0096895&plot=short
    @GET("/")
    Call<Movie> detail(@Query("apikey") String apiKey,
                       @Query("i") String imdbId,
                       @Query("plot") String plot);
}
