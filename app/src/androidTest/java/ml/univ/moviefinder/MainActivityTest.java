package ml.univ.moviefinder;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

// 5.2 : test d'interface (Espresso), exécuté sur l'émulateur
@RunWith(AndroidJUnit4.class)
public class MainActivityTest {

    @Rule
    public ActivityScenarioRule<MainActivity> rule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void typedText_isDisplayed() {
        onView(withId(R.id.etQuery)).perform(typeText("Batman"), closeSoftKeyboard());
        onView(withId(R.id.etQuery)).check(matches(withText("Batman")));
    }

    @Test
    public void searchButton_isClickable() {
        onView(withId(R.id.etQuery)).perform(typeText("Matrix"), closeSoftKeyboard());
        onView(withId(R.id.btnSearch)).perform(click());
        onView(withId(R.id.rvMovies)).check(matches(androidx.test.espresso.matcher
                .ViewMatchers.isDisplayed()));
    }
}
