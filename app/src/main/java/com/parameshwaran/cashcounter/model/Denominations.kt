package com.parameshwaran.cashcounter.model

import androidx.compose.ui.graphics.Color

enum class CashKind { NOTE, COIN }

/** One rupee denomination. [key] is stable and used for storage ("n500", "c10"). */
data class Denomination(
    val value: Int,
    val kind: CashKind,
    val color: Color,
    val darkColor: Color,
    /** True for notes the user added in Settings (can be removed). */
    val custom: Boolean = false,
) {
    val key: String get() = keyOf(kind, value)

    companion object {
        fun keyOf(kind: CashKind, value: Int) = (if (kind == CashKind.NOTE) "n" else "c") + value

        /** Parses a storage key back into (kind, value); null if malformed. */
        fun parse(key: String): Pair<CashKind, Int>? {
            val kind = when (key.firstOrNull()) { 'n' -> CashKind.NOTE; 'c' -> CashKind.COIN; else -> return null }
            val value = key.drop(1).toIntOrNull() ?: return null
            return kind to value
        }
    }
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

    // Gold for ₹20 / ₹10, silver for the rest (as in the reference).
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

    /** Colours used for notes the user adds, picked by value so they stay stable. */
    private val customPalette = listOf(
        Color(0xFFF9A8D4) to Color(0xFFDB2777),
        Color(0xFFA7F3D0) to Color(0xFF059669),
        Color(0xFFFDE68A) to Color(0xFFD97706),
        Color(0xFFBFDBFE) to Color(0xFF2563EB),
        Color(0xFFDDD6FE) to Color(0xFF7C3AED),
        Color(0xFFFECACA) to Color(0xFFDC2626),
    )

    fun customNote(value: Int): Denomination {
        val (c, d) = customPalette[value % customPalette.size]
        return Denomination(value, CashKind.NOTE, c, d, custom = true)
    }

    /** Built-in notes plus the user's extra notes, highest value first. */
    fun notesWith(customValues: Collection<Int>): List<Denomination> =
        (notes + customValues.filter { v -> notes.none { it.value == v } }.map(::customNote))
            .sortedByDescending { it.value }

    fun isBuiltInNote(value: Int) = notes.any { it.value == value }
}
