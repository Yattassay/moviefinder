package ml.univ.moviefinder.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import ml.univ.moviefinder.model.Movie;

// 4.6 : point d'entrée de la base Room (instance unique)
@Database(entities = {Movie.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract FavoriteDao favoriteDao();

    // Room refuse les écritures sur le thread principal : elles passent par IO
    public static final ExecutorService IO = Executors.newFixedThreadPool(2);
    private static volatile AppDatabase instance;

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "moviefinder.db").build();
                }
            }
        }
        return instance;
    }
}
