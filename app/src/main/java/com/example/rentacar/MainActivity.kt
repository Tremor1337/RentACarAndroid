package com.example.rentacar

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rentacar.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val creditManager = CreditManager()

    private var carsViewList: List<Car> = emptyList()   // filtered + sorted
    private var index = 0
    private var currentQuery = ""
    private var sortType = SortType.NONE

    private lateinit var favAdapter: FavouriteAdapter

    // Result from RentActivity
    private val rentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == IntentKeys.RESULT_BOOKED && res.data != null) {
            val carId = res.data!!.getIntExtra(IntentKeys.EXTRA_CAR_ID, -1)
            val days = res.data!!.getIntExtra(IntentKeys.EXTRA_DAYS, 1)
            val car = CarRepository.findById(carId) ?: return@registerForActivityResult
            val total = car.dailyCost * days

            if (creditManager.canAfford(total)) {
                creditManager.deduct(total)
                CarRepository.markRented(carId)

                // Update balance + booking summary
                binding.txtBalance.text = getString(R.string.balance_label, creditManager.balance)
                binding.txtLastBooking.apply {
                    text = "Last booking: ${car.name} — ${days} day(s) • ${car.dailyCost * days} credits"
                    visibility = android.view.View.VISIBLE
                }

                // Rebuild lists / UI
                rebuildList()
            } else {
                Toast.makeText(this, getString(R.string.booking_invalid), Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Keep edge-to-edge, but add insets so header isn't under the status bar
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, bars.top, v.paddingRight, bars.bottom)
            insets
        }

        // Dark mode toggle
        binding.switchTheme.isChecked = isDarkModeOn()
        binding.switchTheme.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        // Balance
        binding.txtBalance.text = getString(R.string.balance_label, creditManager.balance)

        // Favourites Recycler (horizontal)
        binding.recyclerFavourites.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        favAdapter = FavouriteAdapter(emptyList()) { car ->
            // Jump to favourite if visible in current view
            val pos = carsViewList.indexOfFirst { it.id == car.id }
            if (pos >= 0) {
                index = pos
                bindCar(carsViewList[index])
            } else {
                Toast.makeText(this, "This car is rented or filtered out", Toast.LENGTH_SHORT).show()
            }
        }
        binding.recyclerFavourites.adapter = favAdapter

        // Search
        (binding.searchView as SearchView).setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = true
            override fun onQueryTextChange(newText: String?): Boolean {
                currentQuery = newText.orEmpty()
                rebuildList()
                return true
            }
        })

        // Next
        binding.btnNext.setOnClickListener {
            if (carsViewList.isNotEmpty()) {
                index = (index + 1) % carsViewList.size
                bindCar(carsViewList[index])
            }
        }

        // Favourite toggle
        binding.btnFavourite.setOnClickListener {
            currentCar()?.let { car ->
                CarRepository.toggleFavourite(car.id)
                Toast.makeText(this, getString(R.string.fav_toggled_for, car.name), Toast.LENGTH_SHORT).show()
                refreshFavourites()
            }
        }

        // Rent
        binding.btnRent.setOnClickListener {
            val car = currentCar() ?: return@setOnClickListener
            val i = Intent(this, RentActivity::class.java).apply {
                putExtra(IntentKeys.EXTRA_CAR, car)
                putExtra(IntentKeys.EXTRA_BALANCE, creditManager.balance)
            }
            rentLauncher.launch(i)
        }

        // Initial population
        rebuildList()
    }

    // Menu: Sort
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_sort, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        sortType = when (item.itemId) {
            R.id.sort_rating -> SortType.RATING_DESC
            R.id.sort_year   -> SortType.YEAR_DESC
            R.id.sort_cost   -> SortType.COST_ASC
            else             -> SortType.NONE
        }
        rebuildList()
        return true
    }

    // Helpers
    private fun rebuildList() {
        val base = CarRepository.available()

        val filtered = if (currentQuery.isBlank()) base else {
            base.filter {
                it.name.contains(currentQuery, ignoreCase = true) ||
                        it.model.contains(currentQuery, ignoreCase = true)
            }
        }

        carsViewList = when (sortType) {
            SortType.RATING_DESC -> filtered.sortedByDescending { it.rating }
            SortType.YEAR_DESC   -> filtered.sortedByDescending { it.year }
            SortType.COST_ASC    -> filtered.sortedBy { it.dailyCost }
            else                 -> filtered
        }

        index = 0
        if (carsViewList.isNotEmpty()) {
            bindCar(carsViewList[index])
        } else {
            clearCarUI()
            Toast.makeText(this, getString(R.string.no_cars_available), Toast.LENGTH_SHORT).show()
        }

        refreshFavourites()
    }

    private fun refreshFavourites() {
        // Show favourites that are still available (hide rented)
        val favs = CarRepository.favourites().filter { !CarRepository.isRented(it.id) }
        favAdapter.submit(favs)
    }

    private fun currentCar(): Car? =
        carsViewList.takeIf { it.isNotEmpty() }?.get(index)

    private fun bindCar(car: Car) {
        binding.imgCar.setImageResource(car.imageRes)
        binding.txtName.text = "${car.name} — ${car.model}"
        binding.txtModelYearKm.text = "Year ${car.year} • ${car.kilometres} km"
        binding.ratingBar.rating = car.rating
        binding.txtCostPerDay.text = getString(R.string.credits_per_day, car.dailyCost)
    }

    private fun clearCarUI() {
        binding.imgCar.setImageResource(R.drawable.ic_car_placeholder)
        binding.txtName.text = ""
        binding.txtModelYearKm.text = ""
        binding.ratingBar.rating = 0f
        binding.txtCostPerDay.text = ""
    }

    private fun isDarkModeOn(): Boolean {
        val mode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return mode == Configuration.UI_MODE_NIGHT_YES
    }
}
