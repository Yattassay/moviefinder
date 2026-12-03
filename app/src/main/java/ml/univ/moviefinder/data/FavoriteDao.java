package ml.univ.moviefinder.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;
import ml.univ.moviefinder.model.Movie;

// 4.6 : les requêtes sur la table des favoris
@Dao
public interface FavoriteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Movie movie);

    @Delete
    void delete(Movie movie);

    @Query("SELECT * FROM favorites ORDER BY title")
    LiveData<List<Movie>> getAll();

    // 5.3 : lecture d'un favori (à appeler hors du thread principal)
    @Query("SELECT * FROM favorites WHERE imdbId = :id")
    Movie findById(String id);

    @Query("SELECT COUNT(*) FROM favorites WHERE imdbId = :id")
    LiveData<Integer> countById(String id);
}
