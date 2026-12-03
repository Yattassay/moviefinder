package ml.univ.moviefinder.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

// 4.2 : Movie sert à la fois de modèle JSON (Gson) et d'entité de base de données (Room)
@Entity(tableName = "favorites")
public class Movie {
    @PrimaryKey @NonNull
    @SerializedName("imdbID")
    public String imdbId = "";
    @SerializedName("Title")      public String title;
    @SerializedName("Year")       public String year;
    @SerializedName("Poster")     public String poster;
    @SerializedName("Plot")       public String plot;
    @SerializedName("Genre")      public String genre;
    @SerializedName("Director")   public String director;
    @SerializedName("Runtime")    public String runtime;
    @SerializedName("imdbRating") public String imdbRating;

    public Movie() { }

    @Ignore
    public Movie(@NonNull String imdbId, String title, String year, String poster) {
        this.imdbId = imdbId;
        this.title = title;
        this.year = year;
        this.poster = poster;
    }

    @NonNull public String getImdbId() { return imdbId; }
    public String getTitle() { return title; }
    public String getYear() { return year; }
    public String getPoster() { return poster; }
}
