package com.example.digitalwalletdashboard.domain.model

import java.math.BigDecimal

data class ChildProfile(
    val id: String,
    val firstName: String,
    val lastName: String,
    val avatarUrl: String?,
    val age: Int,
    val grade: String,
    val walletBalance: BigDecimal,
    val schoolName: String
) {
    val fullName: String
        get() = "$firstName $lastName"

    val initials: String
        get() = buildString {
            firstName.firstOrNull()?.uppercaseChar()?.let { append(it) }
            lastName.firstOrNull()?.uppercaseChar()?.let { append(it) }
        }.ifBlank { "?" }
}
