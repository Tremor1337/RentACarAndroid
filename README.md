# RentACar

An Android car-rental catalogue and booking prototype built with Kotlin and Material UI. Users can browse seeded vehicles, search by name or model, sort the catalogue, save favourites, and book rentals using a credit balance and per-rental constraints.

## Features

- Car catalogue with ratings, model years, daily prices, and images
- Search by car name or model
- Sort by rating, year, or cost
- Favourites screen with RecyclerView adapter
- Rental flow with day selection and total-cost calculation
- Credit balance and booking validation
- Dark-mode preference
- Instrumentation and unit tests for core interactions and credit rules

## Run locally

Open the project in Android Studio with a compatible Android SDK and run the `app` configuration on an emulator or device.

The app uses local seeded data and does not require an account, backend, or external credentials.

## Structure

- `app/src/main/java/com/example/rentacar` — activities, models, repository, adapters, and booking logic
- `app/src/main/res` — layouts, strings, themes, and drawable resources
- `app/src/test` and `app/src/androidTest` — unit and UI/instrumentation tests

## Author

Redwan Ibney Hasan
