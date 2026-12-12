package com.example.rentacar

class CreditManager(
    initialBalance: Int = 500,
    private val maxPerRental: Int = 400
) {
    var balance: Int = initialBalance
        private set

    fun canAfford(totalCost: Int): Boolean =
        totalCost <= maxPerRental && (balance - totalCost) >= 0

    fun deduct(totalCost: Int) {
        require(canAfford(totalCost)) { "Insufficient credits or exceeds per-rental limit." }
        balance -= totalCost
    }

    fun refund(totalCost: Int) {
        balance += totalCost
    }
}
