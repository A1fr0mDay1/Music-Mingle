package com.example.musicmingle;

import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.contrib.DrawerActions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.ActivityTestRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

@RunWith(AndroidJUnit4.class)
public class LauraSystemTest {
    @Rule
    public ActivityScenarioRule<MainActivity> activityScenarioRule
            = new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void testNavigateToSignup() {
        // click on the Dashboard navigation item
        onView(withId(R.id.main_signup_btn))
                .perform(click());

        // check if sign up username is being displayed
        onView(withId(R.id.signup_username_edt)).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testNavigateToLogin() {
        // click on the Dashboard navigation item
        onView(withId(R.id.main_login_btn))
                .perform(click());

        // check if sign up username is being displayed
        onView(withId(R.id.username_txt)).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testFillSignupForm() throws InterruptedException {
        onView(withId(R.id.main_signup_btn)).perform(click());

        onView(withId(R.id.signup_username_edt))
                .perform(typeText("user"), closeSoftKeyboard());
        onView(withId(R.id.signup_username_edt))
                .check(matches(withText("user")));


        onView(withId(R.id.email_edt))
                .perform(typeText("user@email.com"), closeSoftKeyboard());
        onView(withId(R.id.email_edt))
                .check(matches(withText("user@email.com")));
    }

    @Test
    public void testFillLoginForm() throws InterruptedException {
        onView(withId(R.id.main_login_btn)).perform(click());

        onView(withId(R.id.username_txt))
                .perform(typeText("user"), closeSoftKeyboard());
        onView(withId(R.id.username_txt))
                .check(matches(withText("user")));
    }
}
