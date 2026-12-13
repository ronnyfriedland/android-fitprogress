package de.ronnyfriedland.model

/** Single training record containing date, optional weight, completed repetitions, rounds, and creation timestamp. */
data class Entry(
    val date: String,
    val weight: Double?,
    val reps: Int,
    val rounds: Int = 1,
    val timestamp: Long = System.currentTimeMillis(),
)