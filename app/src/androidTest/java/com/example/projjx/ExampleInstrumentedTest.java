package com.example.projjx;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {
    @Rule public ActivityScenarioRule<MainActivity> screen = new ActivityScenarioRule<>(MainActivity.class);

    @Test public void rubIsThirdCurrency() {
        onView(withId(R.id.rub)).perform(click());
        onView(withId(R.id.to)).check(matches(withText("RUB")));
    }

    @Test public void calculateAndSwap() {
        onView(withId(R.id.amount)).perform(replaceText("10000"), closeSoftKeyboard());
        onView(withId(R.id.result)).check(matches(withText("20,00")));
        onView(withId(R.id.swap)).perform(click());
        onView(withId(R.id.to)).check(matches(withText("KZT")));
    }
}
