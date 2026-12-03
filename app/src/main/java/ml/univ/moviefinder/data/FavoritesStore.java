package ml.univ.moviefinder.data;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

// 3.5 : stockage des identifiants IMDb favoris dans les SharedPreferences
public class FavoritesStore {
    private static final String PREFS = "moviefinder_prefs";
    private static final String KEY = "favorites";
    private final SharedPreferences prefs;

    public FavoritesStore(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public Set<String> getAll() {
        // copie obligatoire : l'ensemble renvoyé ne doit pas être modifié
        return new HashSet<>(prefs.getStringSet(KEY, new HashSet<>()));
    }

    public boolean isFavorite(String imdbId) {
        return getAll().contains(imdbId);
    }

    public void toggle(String imdbId) {
        Set<String> set = getAll();
        if (!set.remove(imdbId)) set.add(imdbId);
        prefs.edit().putStringSet(KEY, set).apply();
    }
}
