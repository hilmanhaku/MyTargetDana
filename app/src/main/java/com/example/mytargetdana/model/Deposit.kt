package com.example.mytargetdana.model

import com.google.firebase.firestore.DocumentId

data class Deposit(
    @DocumentId
    val id: String = "",
    val targetId: String = "",
    val targetTitle: String = "",
    val userId: String = "",
    val amount: Double = 0.0,
    val date: String = "",
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
