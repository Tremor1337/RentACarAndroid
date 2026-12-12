package com.example.rentacar

import org.junit.Assert.*
import org.junit.Test

class CreditManagerTest {

    @Test
    fun canAfford_respectsPerRentalCap() {
        val cm = CreditManager(initialBalance = 500, maxPerRental = 400)
        assertTrue(cm.canAfford(400))
        assertFalse(cm.canAfford(401))
    }

    @Test
    fun deduct_and_refund_updateBalance() {
        val cm = CreditManager(initialBalance = 500)
        cm.deduct(120)
        assertEquals(380, cm.balance)
        cm.refund(120)
        assertEquals(500, cm.balance)
    }

    @Test(expected = IllegalArgumentException::class)
    fun deduct_throws_whenNotAffordable() {
        val cm = CreditManager(initialBalance = 100)
        cm.deduct(500) // exceeds cap/balance -> throws
    }
}
