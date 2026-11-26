package ml.univ.moviefinder.model;
import java.util.ArrayList;
import java.util.List;
public final class FakeData {
    private FakeData() { }
    public static List<Movie> movies() {
        List<Movie> list = new ArrayList<>();
        list.add(new Movie("tt1375666", "Inception", "2010", null));
        list.add(new Movie("tt0468569", "The Dark Knight", "2008", null));
        list.add(new Movie("tt0816692", "Interstellar", "2014", null));
        list.add(new Movie("tt0133093", "The Matrix", "1999", null));
        list.add(new Movie("tt0110912", "Pulp Fiction", "1994", null));
        list.add(new Movie("tt0109830", "Forrest Gump", "1994", null));
        list.add(new Movie("tt0137523", "Fight Club", "1999", null));
        list.add(new Movie("tt0068646", "The Godfather", "1972", null));
        list.add(new Movie("tt0172495", "Gladiator", "2000", null));
        list.add(new Movie("tt0120338", "Titanic", "1997", null));
        return list;
    }
}