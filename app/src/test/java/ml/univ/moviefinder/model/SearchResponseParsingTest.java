package ml.univ.moviefinder.model;

import static org.junit.Assert.*;

import com.google.gson.Gson;
import org.junit.Test;

// 5.1 : vérifie que le modèle correspond au JSON de l'API
public class SearchResponseParsingTest {

    private static final String OK =
            "{\"Search\":[{\"Title\":\"Batman\",\"Year\":\"1989\"," +
            "\"imdbID\":\"tt0096895\",\"Type\":\"movie\",\"Poster\":\"N/A\"}]," +
            "\"totalResults\":\"1\",\"Response\":\"True\"}";

    private static final String KO =
            "{\"Response\":\"False\",\"Error\":\"Movie not found!\"}";

    @Test
    public void parse_success() {
        SearchResponse r = new Gson().fromJson(OK, SearchResponse.class);
        assertEquals("True", r.response);
        assertEquals(1, r.results.size());
        assertEquals("Batman", r.results.get(0).getTitle());
        assertEquals("tt0096895", r.results.get(0).getImdbId());
    }

    @Test
    public void parse_error() {
        SearchResponse r = new Gson().fromJson(KO, SearchResponse.class);
        assertEquals("False", r.response);
        assertNull(r.results);
        assertEquals("Movie not found!", r.error);
    }
}
