package com.finanzpilot.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: String, // "cash", "bank", "credit_card", "savings"
    val balance: Double = 0.0,
    val icon: String = "AccountBalance",
    val color: Long = 0xFF1565C0
)
