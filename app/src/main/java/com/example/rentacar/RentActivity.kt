package com.example.rentacar

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.rentacar.databinding.ActivityRentBinding
import com.google.android.material.snackbar.Snackbar

class RentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRentBinding
    private lateinit var car: Car
    private var currentDays = 1
    private var currentBalance = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // read inputs
        car = intent.getParcelableExtra(IntentKeys.EXTRA_CAR)!!
        currentBalance = intent.getIntExtra(IntentKeys.EXTRA_BALANCE, 0)

        // UI seed
        binding.imgCarRent.setImageResource(car.imageRes)
        binding.txtCarNameRent.text = "${car.name} — ${car.model}"
        binding.sliderDays.value = 1f
        updateTotal()

        // Slider listener
        binding.sliderDays.addOnChangeListener { _, value, _ ->
            currentDays = value.toInt()
            updateTotal()
        }

        // Save
        binding.btnSave.setOnClickListener {
            val total = car.dailyCost * currentDays
            val perRentalOk = total <= 400
            val balanceOk = (currentBalance - total) >= 0

            if (!perRentalOk || !balanceOk) {
                Snackbar.make(
                    binding.root,
                    getString(R.string.booking_invalid),
                    Snackbar.LENGTH_SHORT
                ).show()
                // stay on this screen until fixed or cancelled
                return@setOnClickListener
            }

            // return result
            val data = Intent()
                .putExtra(IntentKeys.EXTRA_CAR_ID, car.id)
                .putExtra(IntentKeys.EXTRA_DAYS, currentDays)

            setResult(IntentKeys.RESULT_BOOKED, data)
            Toast.makeText(this, getString(R.string.booking_ok, car.name), Toast.LENGTH_SHORT).show()
            finish()
        }

        // Cancel
        binding.btnCancel.setOnClickListener {
            Toast.makeText(this, getString(R.string.booking_cancelled), Toast.LENGTH_SHORT).show()
            setResult(RESULT_CANCELED)
            finish()
        }
    }

    private fun updateTotal() {
        val total = car.dailyCost * currentDays
        binding.txtTotalCost.text = getString(R.string.total_cost, total)
    }
}
