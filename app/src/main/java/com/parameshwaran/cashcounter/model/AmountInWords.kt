package com.parameshwaran.cashcounter.model

/** Formatting helpers using the Indian numbering system (lakh / crore). */
object IndianFormat {

    private val ones = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
        "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen",
        "Eighteen", "Nineteen",
    )
    private val tens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety",
    )

    private fun belowHundred(n: Int): String =
        if (n < 20) ones[n] else listOf(tens[n / 10], ones[n % 10]).filter { it.isNotEmpty() }.joinToString(" ")

    private fun belowThousand(n: Int): String {
        val parts = mutableListOf<String>()
        if (n >= 100) parts += ones[n / 100] + " Hundred"
        if (n % 100 > 0) parts += belowHundred(n % 100)
        return parts.joinToString(" ")
    }

    /** 3000 -> "Three Thousand Rupees Only", 0 -> "Zero Rupees". */
    fun toWords(amount: Long): String {
        if (amount <= 0L) return "Zero Rupees"
        var n = amount
        val parts = mutableListOf<String>()
        val crore = n / 10_000_000; n %= 10_000_000
        val lakh = n / 100_000; n %= 100_000
        val thousand = n / 1_000; n %= 1_000
        if (crore > 0) parts += (if (crore >= 1000) toWords(crore).removeSuffix(" Rupees Only") else belowThousand(crore.toInt())) + " Crore"
        if (lakh > 0) parts += belowHundred(lakh.toInt()) + " Lakh"
        if (thousand > 0) parts += belowHundred(thousand.toInt()) + " Thousand"
        if (n > 0) parts += belowThousand(n.toInt())
        val word = if (amount == 1L) "Rupee" else "Rupees"
        return parts.joinToString(" ") + " $word Only"
    }

    /** 123456 -> "1,23,456". */
    fun group(amount: Long): String {
        val negative = amount < 0
        val s = kotlin.math.abs(amount).toString()
        if (s.length <= 3) return (if (negative) "-" else "") + s
        val last3 = s.takeLast(3)
        var rest = s.dropLast(3)
        val chunks = mutableListOf<String>()
        while (rest.length > 2) {
            chunks.add(0, rest.takeLast(2))
            rest = rest.dropLast(2)
        }
        if (rest.isNotEmpty()) chunks.add(0, rest)
        return (if (negative) "-" else "") + chunks.joinToString(",") + "," + last3
    }

    fun rupees(amount: Long): String = "₹" + group(amount)
}
