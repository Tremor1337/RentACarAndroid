package com.example.rentacar

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.NoMatchingViewException
import androidx.test.espresso.ViewAssertion
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.`is`

class RecyclerViewItemCountAssertion private constructor(
    private val expectedCount: Int
) : ViewAssertion {

    override fun check(view: View?, noViewFoundException: NoMatchingViewException?) {
        if (noViewFoundException != null) throw noViewFoundException
        val rv = view as RecyclerView
        val actual = rv.adapter?.itemCount ?: 0
        assertThat(actual, `is`(expectedCount))
    }

    companion object {
        fun withItemCount(expected: Int) = RecyclerViewItemCountAssertion(expected)
    }
}
