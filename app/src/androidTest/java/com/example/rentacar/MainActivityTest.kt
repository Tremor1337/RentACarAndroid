package com.example.rentacar

import android.view.View
import android.widget.EditText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import com.google.android.material.slider.Slider
import org.hamcrest.CoreMatchers.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    // --- helpers (local) ---
    private fun setSliderValue(value: Float) = object : androidx.test.espresso.ViewAction {
        override fun getDescription() = "Set Slider value to $value"
        override fun getConstraints() = isAssignableFrom(Slider::class.java)
        override fun perform(uiController: androidx.test.espresso.UiController?, view: View?) {
            (view as Slider).value = value
            uiController?.loopMainThreadUntilIdle()
        }
    }

    // --- tests ---

    @Test
    fun balance_startsAt500() {
        onView(withId(R.id.txtBalance))
            .check(matches(withText(containsString("500"))))
    }

    @Test
    fun nextButton_cyclesToSecondCar() {
        // First car is Honda Civic (as seeded)
        onView(withId(R.id.txtName))
            .check(matches(withText(containsString("Honda Civic"))))

        onView(withId(R.id.btnNext)).perform(click())

        onView(withId(R.id.txtName))
            .check(matches(withText(containsString("Hyundai i30"))))
    }


    @Test
    fun rent_valid_oneDay_deductsBalance_andRemovesCar() {
        // Ensure first is Honda Civic
        onView(withId(R.id.txtName))
            .check(matches(withText(containsString("Honda Civic"))))

        // Rent with default 1 day (<=400)
        onView(withId(R.id.btnRent)).perform(click())
        onView(withId(R.id.btnSave)).perform(click())

        // Back on main: balance should show 405 (=500-95) and first car is no longer Honda
        onView(withId(R.id.txtBalance))
            .check(matches(withText(containsString("405"))))

        onView(withId(R.id.txtName))
            .check(matches(not(withText(containsString("Honda Civic")))))
    }

    @Test
    fun rent_invalid_over400_showsError_andStaysOnRentScreen() {
        // Move to a car (any daily cost works; 7 days will exceed 400)
        onView(withId(R.id.btnNext)).perform(click())

        // Open rent
        onView(withId(R.id.btnRent)).perform(click())

        // Set slider to 7 days and try to save
        onView(withId(R.id.sliderDays)).perform(setSliderValue(7f))
        onView(withId(R.id.btnSave)).perform(click())

        // Snackbar text should be visible
        onView(withText(R.string.booking_invalid))
            .check(matches(isDisplayed()))
    }

    @Test
    fun favourites_toggle_updatesRecycler() {
        // Ensure empty at start
        onView(withId(R.id.recyclerFavourites))
            .check(RecyclerViewItemCountAssertion.withItemCount(0))

        // Toggle favourite for current car
        onView(withId(R.id.btnFavourite)).perform(click())

        // Now one item in the favourites list
        onView(withId(R.id.recyclerFavourites))
            .check(RecyclerViewItemCountAssertion.withItemCount(1))
    }
}
