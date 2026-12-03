package ml.univ.moviefinder.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

// 4.2 : enveloppe de la réponse de recherche (?s=...)
public class SearchResponse {
    @SerializedName("Search")       public List<Movie> results;
    @SerializedName("totalResults") public String totalResults;
    // "True" ou "False" : un échec arrive avec un code HTTP 200
    @SerializedName("Response")     public String response;
    @SerializedName("Error")        public String error;
}
