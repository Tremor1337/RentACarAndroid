package com.example.rentacar

object CarRepository {

    // five seed cars — uses your drawable filenames already in /res/drawable
    private val seedCars = listOf(
        Car(
            id = 1,
            name = "Honda Civic",
            model = "VTi-LX",
            year = 2022,
            rating = 4.7f,
            kilometres = 18_200,
            dailyCost = 95,
            imageRes = R.drawable.car_honda_civic_2022
        ),
        Car(
            id = 2,
            name = "Hyundai i30",
            model = "Active",
            year = 2020,
            rating = 4.4f,
            kilometres = 33_900,
            dailyCost = 75,
            imageRes = R.drawable.car_hyundai_i30_2020
        ),
        Car(
            id = 3,
            name = "Kia Sportage",
            model = "S",
            year = 2021,
            rating = 4.3f,
            kilometres = 28_700,
            dailyCost = 80,
            imageRes = R.drawable.car_kia_sportage_2021
        ),
        Car(
            id = 4,
            name = "Mazda CX-5",
            model = "Touring",
            year = 2019,
            rating = 4.5f,
            kilometres = 41_300,
            dailyCost = 90,
            imageRes = R.drawable.car_mazda_cx5_2019
        ),
        Car(
            id = 5,
            name = "Toyota Corolla",
            model = "Ascent Sport",
            year = 2021,
            rating = 4.6f,
            kilometres = 26_500,
            dailyCost = 85,
            imageRes = R.drawable.car_toyota_corolla_2021
        )
    )

    private val rentedIds = mutableSetOf<Int>()
    private val favouriteIds = mutableSetOf<Int>()

    fun available(): List<Car> = seedCars.filterNot { it.id in rentedIds }

    fun markRented(id: Int) { rentedIds += id }
    fun cancelRent(id: Int) { rentedIds -= id }
    fun isRented(id: Int) = id in rentedIds

    fun findById(id: Int): Car? = (available() + favourites()).find { it.id == id }

    fun toggleFavourite(id: Int) {
        if (!favouriteIds.add(id)) favouriteIds.remove(id)
    }
    fun favourites(): List<Car> = seedCars.filter { it.id in favouriteIds }
}
