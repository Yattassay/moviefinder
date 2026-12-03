package ml.univ.moviefinder.model;

import com.google.gson.annotations.SerializedName;

// Exercice : réponse de l'API OMDb pour une recherche par titre exact (?t=...)
public class OmdbResponse {
    @SerializedName("Title")    public String titre;
    @SerializedName("Poster")   public String image;
    @SerializedName("Released") public String dateSortie;
    @SerializedName("Actors")   public String acteurs;
    @SerializedName("Director") public String realisateur;
    // "True" ou "False" : un échec arrive avec un code HTTP 200
    @SerializedName("Response") public String response;
    @SerializedName("Error")    public String error;
}
