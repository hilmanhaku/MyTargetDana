package com.example.mytargetdana.model

import com.google.firebase.firestore.DocumentId

data class Target(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val targetAmount: Double = 0.0,
    val currentAmount: Double = 0.0,
    val deadline: String = "", // Format: YYYY-MM-DD or DD/MM/YYYY
    val category: String = "Lainnya",
    val colorHex: String = "#007A78",
    val imageUrl: String = "",
    val reminderFrequency: String = "Mingguan", // Harian, Mingguan, Bulanan
    val savingsPlanFrequency: String = "Mingguan", // Harian, Mingguan, Bulanan
    val savingsPlanAmount: Double = 0.0,
    val reminderActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    val progressPercentage: Int
        get() = if (targetAmount > 0) ((currentAmount / targetAmount) * 100).coerceAtMost(100.0).toInt() else 0

    val remainingAmount: Double
        get() = (targetAmount - currentAmount).coerceAtLeast(0.0)
}
