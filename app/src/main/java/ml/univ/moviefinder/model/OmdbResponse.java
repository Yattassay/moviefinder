package ml.univ.moviefinder.model;

import com.google.gson.annotations.SerializedName;

// Exercice : réponse de l'API OMDb pour une recherche par titre exact (?t=...)
public class OmdbResponse {
    @SerializedName("Title")      public String title;
    @SerializedName("Year")       public String year;
    @SerializedName("Genre")      public String genre;
    @SerializedName("Director")   public String director;
    @SerializedName("Runtime")    public String runtime;
    @SerializedName("Plot")       public String plot;
    @SerializedName("Poster")     public String poster;
    @SerializedName("imdbID")     public String imdbId;
    @SerializedName("imdbRating") public String imdbRating;
    // "True" ou "False" : un échec arrive avec un code HTTP 200
    @SerializedName("Response")   public String response;
    @SerializedName("Error")      public String error;
}
