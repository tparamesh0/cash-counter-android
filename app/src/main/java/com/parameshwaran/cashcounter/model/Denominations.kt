package com.parameshwaran.cashcounter.model

import androidx.compose.ui.graphics.Color

enum class CashKind { NOTE, COIN }

/** One rupee denomination. [key] is stable and used for storage. */
data class Denomination(
    val value: Int,
    val kind: CashKind,
    val color: Color,
    val darkColor: Color,
) {
    val key: String get() = (if (kind == CashKind.NOTE) "n" else "c") + value
}

object Denominations {
    val notes = listOf(
        Denomination(500, CashKind.NOTE, Color(0xFFD9DDD2), Color(0xFF7E8574)),
        Denomination(200, CashKind.NOTE, Color(0xFFFBBF6A), Color(0xFFE07B12)),
        Denomination(100, CashKind.NOTE, Color(0xFFD9C6F7), Color(0xFF8B6CD8)),
        Denomination(50, CashKind.NOTE, Color(0xFFA5E4F3), Color(0xFF2BA6C9)),
        Denomination(20, CashKind.NOTE, Color(0xFFE5EC94), Color(0xFFA5AE2E)),
        Denomination(10, CashKind.NOTE, Color(0xFFEDC3A8), Color(0xFFB9784F)),
    )

    // Gold = bimetallic look for ₹20 / ₹10, silver for the rest (as in the reference).
    private val gold = Color(0xFFF2B526)
    private val goldDark = Color(0xFFB7791F)
    private val silver = Color(0xFFDADDE3)
    private val silverDark = Color(0xFF9CA3AF)

    val coins = listOf(
        Denomination(20, CashKind.COIN, gold, goldDark),
        Denomination(10, CashKind.COIN, gold, goldDark),
        Denomination(5, CashKind.COIN, silver, silverDark),
        Denomination(2, CashKind.COIN, silver, silverDark),
        Denomination(1, CashKind.COIN, silver, silverDark),
    )

    val all = notes + coins
}
