package com.example.rentacar

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Car(
    val id: Int,
    val name: String,
    val model: String,
    val year: Int,
    val rating: Float,      // 1..5
    val kilometres: Int,    // e.g., 26500
    val dailyCost: Int,     // credits per day
    val imageRes: Int       // R.drawable.*
) : Parcelable
