package com.example.musicmingle;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.ActivityTestRule;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;

@RunWith(AndroidJUnit4.class)
public class NoahSystemTest {

    @Rule
    public ActivityTestRule<LoginActivity> activityRule =
            new ActivityTestRule<>(LoginActivity.class);

    @Test
    public void loginNavigatesToMainFeed() throws InterruptedException {
        // Fill in username and password
        onView(withId(R.id.username_txt)).perform(typeText("coolguy123"), closeSoftKeyboard());
        onView(withId(R.id.password_txt)).perform(typeText("supersecure"), closeSoftKeyboard());

        // Tap the login button
        onView(withId(R.id.login_btn)).perform(click());

        // Optional delay while Volley + Activity transitions
        Thread.sleep(1500);

        // Verify arrival in MainFeedActivity by checking for a known view
        onView(withId(R.id.review_container))
                .check(matches(isDisplayed()));
    }

    @Test
    public void loggedInUserProfileFromMainFeed() throws InterruptedException {
        onView(withId(R.id.username_txt))
                .perform(typeText("coolguy123"), closeSoftKeyboard());

        onView(withId(R.id.password_txt))
                .perform(typeText("supersecure"), closeSoftKeyboard());

        onView(withId(R.id.login_btn)).perform(click());

        Thread.sleep(2000); // Wait for feed to load

        onView(withId(R.id.profile_icon))
                .check(matches(isDisplayed()))
                .perform(click());

        onView(withId(R.id.profile_username))
                .check(matches(withText("coolguy123")));
    }



    @Test
    public void testVisitUserProfileFromFriendsList() throws InterruptedException {
        // Login
        onView(withId(R.id.username_txt))
                .perform(typeText("coolguy123"), closeSoftKeyboard());

        onView(withId(R.id.password_txt))
                .perform(typeText("supersecure"), closeSoftKeyboard());

        onView(withId(R.id.login_btn)).perform(click());

        Thread.sleep(2000); // wait for main feed

        // Open the profile
        onView(withId(R.id.profile_icon)).perform(click());

        Thread.sleep(1000); // wait for profile to load

        // Click "Friends List"
        onView(withId(R.id.friends_button)).perform(click());

        Thread.sleep(1000); // wait for list

        // Tap a followed username (e.g. "followeduser1")
        onView(withText("user1")).perform(click());

        Thread.sleep(1000); // wait for profile

        // Check profile_username matches clicked name
        onView(withId(R.id.profile_username))
                .check(matches(withText("user1")));
    }

    @Test
    public void testViewUserReviewListFromFriendsList() throws InterruptedException {
        onView(withId(R.id.username_txt))
                .perform(typeText("coolguy123"), closeSoftKeyboard());

        onView(withId(R.id.password_txt))
                .perform(typeText("supersecure"), closeSoftKeyboard());

        onView(withId(R.id.login_btn)).perform(click());

        Thread.sleep(2000); // wait for main feed

        // Open the profile
        onView(withId(R.id.profile_icon)).perform(click());

        Thread.sleep(1000); // wait for profile to load

        // Click "Friends List"
        onView(withId(R.id.friends_button)).perform(click());

        Thread.sleep(1000); // wait for list

        // Tap a followed username (e.g. "followeduser1")
        onView(withText("user1")).perform(click());

        Thread.sleep(1000); // wait for profile

        // Click "Your Reviews"
        onView(withId(R.id.reviews_button)).perform(click());

    }

    @Test
    public void testEditUserProfile() throws InterruptedException {
        login();
        goToMyProfile();
        onView(withId(R.id.settings_button)).perform(click());

        onView(withId(R.id.new_username_txt)).perform(typeText("newuser"), closeSoftKeyboard());
        onView(withId(R.id.new_password_txt)).perform(typeText("newpass123"), closeSoftKeyboard());
        onView(withId(R.id.new_bio_txt)).perform(typeText("Updated bio!"), closeSoftKeyboard());

        onView(withId(R.id.save_btn)).perform(click());
        pause(1000); // Allow return to profile
    }


    @Test
    public void testFollowAndUnfollowUser() throws InterruptedException {
        login();
        goToFriendsList();
        tapUserInFriendsList("user1");

        onView(withId(R.id.follow_button)).check(matches(isDisplayed()));
        onView(withId(R.id.follow_button)).perform(click());
        pause(500); // Follow success

        onView(withId(R.id.follow_button)).perform(click()); // Unfollow
    }


    @Test
    public void testReviewListDisplaysProperly() throws InterruptedException {
        login();
        goToMyProfile();
        onView(withId(R.id.reviews_button)).perform(click());

        onView(withId(R.id.reviews_container)).check(matches(isDisplayed()));
    }


    @Test
    public void testCancelEditProfile() throws InterruptedException {
        login();
        goToMyProfile();
        onView(withId(R.id.settings_button)).perform(click());

        onView(withId(R.id.new_username_txt)).perform(typeText("temp"), closeSoftKeyboard());
        onView(withId(R.id.cancel_btn)).perform(click());

        onView(withId(R.id.profile_username)).check(matches(isDisplayed()));
    }




    // Logs in with given credentials
    private void loginWith(String username, String password) throws InterruptedException {
        onView(withId(R.id.username_txt)).perform(typeText(username), closeSoftKeyboard());
        onView(withId(R.id.password_txt)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.login_btn)).perform(click());
        Thread.sleep(2000); // Wait for transition
    }

    // Logs in as the default test user
    private void login() throws InterruptedException {
        loginWith("coolguy123", "supersecure");
    }

    // Navigates to the logged-in user's profile
    private void goToMyProfile() throws InterruptedException {
        onView(withId(R.id.profile_icon)).perform(click());
        Thread.sleep(1000); // Wait for profile screen to load
    }

    // Navigates to the friends list
    private void goToFriendsList() throws InterruptedException {
        goToMyProfile();
        onView(withId(R.id.friends_button)).perform(click());
        Thread.sleep(1000); // Wait for friends list
    }

    // Taps a user's name in the friends list
    private void tapUserInFriendsList(String username) throws InterruptedException {
        onView(withText(username)).perform(click());
        Thread.sleep(1000); // Wait for user profile to load
    }

    // Waits a bit (can be reused to keep tests cleaner)
    private void pause(long millis) throws InterruptedException {
        Thread.sleep(millis);
    }





}
