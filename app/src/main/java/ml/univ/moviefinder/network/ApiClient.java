package ml.univ.moviefinder.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

// Exercice puis 4.3 : client Retrofit unique pour toute l'application
public final class ApiClient {
    private static OmdbApi api;

    private ApiClient() { }

    public static synchronized OmdbApi get() {
        if (api == null) {
            api = new Retrofit.Builder()
                    .baseUrl("https://www.omdbapi.com/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(OmdbApi.class);
        }
        return api;
    }
}
